const registerForm = document.getElementById('registerForm');
const registerError = document.getElementById('registerError');

registerForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    registerError.hidden = true;

    const formData = new FormData(registerForm);

    try {
        const response = await fetch(registerForm.action, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: formData.get('username'),
                password: formData.get('password'),
                nomeCompleto: formData.get('nomeCompleto'),
                telefone: formData.get('telefone'),
                dataNascimento: formData.get('dataNascimento')
            })
        });

        const result = await response.json();
        if (!response.ok) {
            throw new Error(result.message || 'Não foi possível criar a conta.');
        }

        window.location.assign('paginas/home.html');
    } catch (error) {
        registerError.textContent = error.message || 'Não foi possível conectar ao servidor.';
        registerError.hidden = false;
    }
});
