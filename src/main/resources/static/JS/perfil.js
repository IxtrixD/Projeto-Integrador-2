const identityName = document.querySelector('.identity-card h2');
const identityRole = document.querySelector('.identity-role');
const detailItems = document.querySelectorAll('.detail-item dd');
const profileForm = document.getElementById('profileForm');
const profileMessage = document.getElementById('profileMessage');
const editButton = document.getElementById('editProfileButton');
const cancelButton = document.getElementById('cancelProfileEdit');
const logoutButton = document.getElementById('logoutButton');

async function loadProfile() {
    const response = await fetch('/api/perfil');
    if (response.status === 401) {
        window.location.assign('../index.html');
        return;
    }
    if (!response.ok) throw new Error('Não foi possível carregar o perfil.');

    const profile = await response.json();
    const name = profile.nomeCompleto || 'Paciente';
    localStorage.setItem('unitodonto-profile', JSON.stringify(profile));
    window.dispatchEvent(new CustomEvent('unitodonto-profile-updated', { detail: profile }));
    if (identityName) identityName.textContent = name;
    if (identityRole) identityRole.textContent = 'Paciente UnitOdonto';
    if (detailItems[0]) detailItems[0].textContent = name;
    if (detailItems[1]) detailItems[1].textContent = profile.username || 'Não informado';
    if (detailItems[2]) detailItems[2].textContent = profile.telefone || 'Não informado';
    if (detailItems[3]) detailItems[3].textContent = profile.dataNascimento ? formatDate(profile.dataNascimento) : 'Não informado';

    if (!profileForm) return;
    profileForm.elements.nomeCompleto.value = name === 'Paciente' ? '' : name;
    profileForm.elements.username.value = profile.username || '';
    profileForm.elements.telefone.value = profile.telefone || '';
    profileForm.elements.dataNascimento.value = profile.dataNascimento || '';
}

function formatDate(value) {
    const [year, month, day] = value.split('-');
    return day && month && year ? `${day}/${month}/${year}` : value;
}

editButton?.addEventListener('click', () => {
    document.querySelector('.details-list').hidden = true;
    profileForm.hidden = false;
    profileForm.elements.nomeCompleto.focus();
});

cancelButton?.addEventListener('click', () => {
    profileForm.hidden = true;
    document.querySelector('.details-list').hidden = false;
    profileMessage.hidden = true;
});

profileForm?.addEventListener('submit', async (event) => {
    event.preventDefault();
    profileMessage.hidden = true;

    try {
        const formData = new FormData(profileForm);
        const response = await fetch('/api/perfil', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                nomeCompleto: formData.get('nomeCompleto'),
                telefone: formData.get('telefone'),
                dataNascimento: formData.get('dataNascimento')
            })
        });
        if (!response.ok) throw new Error('Não foi possível atualizar o perfil.');

        await loadProfile();
        profileForm.hidden = true;
        document.querySelector('.details-list').hidden = false;
    } catch (error) {
        profileMessage.textContent = error.message;
        profileMessage.hidden = false;
    }
});

logoutButton?.addEventListener('click', async () => {
    await fetch('/logout', { method: 'POST' });
    window.location.assign('../index.html');
});

loadProfile().catch((error) => {
    profileMessage.textContent = error.message;
    profileMessage.hidden = false;
});
