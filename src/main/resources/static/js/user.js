window.initUserPage = function() {
    console.log('🛠 Инициализация User Page');
    fetch('/api/users/me')
        .then(r => r.json())
        .then(u => {
            document.getElementById('u-id').textContent = u.id;
            document.getElementById('u-fn').textContent = u.firstName;
            document.getElementById('u-ln').textContent = u.lastName;
            document.getElementById('u-age').textContent = u.age;
            document.getElementById('u-email').textContent = u.email;
            document.getElementById('u-role').textContent = u.formattedRoles ||
                (u.roles ? u.roles.map(r => r.name.replace('ROLE_', '')).join(', ') : '');
        })
        .catch(e => console.error('Failed to load profile:', e));
};

document.addEventListener('DOMContentLoaded', () => {
    window.initUserPage();
});