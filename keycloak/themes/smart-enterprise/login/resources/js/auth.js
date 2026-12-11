function setPasswordToggle(button, input) {
  if (!input) return;
  button.addEventListener('click', function () {
    var visible = input.type === 'text';
    input.type = visible ? 'password' : 'text';
    button.textContent = visible ? 'Show' : 'Hide';
  });
}

function passwordStrengthLabel(value) {
  var score = 0;
  if (value.length >= 12) score++;
  if (/[A-Z]/.test(value)) score++;
  if (/[a-z]/.test(value)) score++;
  if (/[0-9]/.test(value)) score++;
  if (/[^A-Za-z0-9]/.test(value)) score++;
  if (score <= 2) return 'Password strength: weak';
  if (score <= 4) return 'Password strength: medium';
  return 'Password strength: strong';
}

document.addEventListener('DOMContentLoaded', function () {
  var toggles = document.querySelectorAll('[data-password-toggle]');
  toggles.forEach(function (toggle) {
    var target = toggle.getAttribute('data-password-toggle');
    var input = target ? document.getElementById(target) : null;
    setPasswordToggle(toggle, input);
  });

  var passwordInput = document.getElementById('password');
  var strength = document.getElementById('password-strength');
  if (passwordInput && strength) {
    passwordInput.addEventListener('input', function () {
      strength.textContent = passwordStrengthLabel(passwordInput.value);
    });
  }
});
