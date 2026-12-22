<!DOCTYPE html>
<html class="${properties.kcHtmlClass!}" lang="${lang!}">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>${msg("registerTitle")}</title>
  <link rel="icon" type="image/svg+xml" href="${url.resourcesPath}/img/smart-enterprise.svg" />
  <link href="${url.resourcesPath}/css/auth.css" rel="stylesheet" />
  <script defer src="${url.resourcesPath}/js/auth.js"></script>
</head>
<body>
<main class="auth-page">
  <section class="auth-brand" aria-hidden="true">
    <div class="brand-mark">
      <img src="${url.resourcesPath}/img/smart-enterprise.svg" alt="" width="42" height="42" />
      <span>Smart Enterprise<small>Gestion d’entreprise</small></span>
    </div>
    <div class="auth-orbit">
      <span class="auth-orbit-ring orbit-one"></span>
      <span class="auth-orbit-ring orbit-two"></span>
      <span class="auth-orbit-ring orbit-three"></span>
      <span class="auth-orbit-core"><img src="${url.resourcesPath}/img/smart-enterprise.svg" alt="" /></span>
    </div>
    <div class="auth-intro">
      <h2>Join your enterprise workspace.</h2>
      <p>Register securely and verify your email before accessing protected resources.</p>
    </div>
  </section>

  <section class="auth-card" aria-label="${msg("registerTitle")}">
    <header>
      <p class="overline">${realm.displayName!''}</p>
      <h1>${msg("doRegister")}</h1>
      <p>All fields are required.</p>
    </header>

    <#if message?has_content>
      <div class="alert ${message.type!'info'}" role="alert">
        ${kcSanitize(message.summary)?no_esc}
      </div>
    </#if>

    <form id="kc-register-form" action="${url.registrationAction}" method="post" novalidate>
      <div class="field-grid">
        <label class="field" for="firstName">
          <span>${msg("firstName")}</span>
          <input id="firstName" name="firstName" type="text" value="${(register.formData.firstName!'')}" autocomplete="given-name" required />
        </label>
        <label class="field" for="lastName">
          <span>${msg("lastName")}</span>
          <input id="lastName" name="lastName" type="text" value="${(register.formData.lastName!'')}" autocomplete="family-name" required />
        </label>
      </div>

      <label class="field" for="username">
        <span>${msg("username")}</span>
        <input id="username" name="username" type="text" value="${(register.formData.username!'')}" autocomplete="username" required />
      </label>

      <label class="field" for="email">
        <span>${msg("email")}</span>
        <input id="email" name="email" type="email" value="${(register.formData.email!'')}" autocomplete="email" required />
      </label>

      <label class="field" for="password">
        <span>${msg("password")}</span>
        <div class="password-row">
          <input id="password" name="password" type="password" autocomplete="new-password" required />
          <button type="button" class="password-toggle" data-password-toggle="password">Show</button>
        </div>
      </label>

      <p id="password-strength" class="strength-indicator" aria-live="polite"></p>

      <label class="field" for="password-confirm">
        <span>${msg("passwordConfirm")}</span>
        <div class="password-row">
          <input id="password-confirm" name="password-confirm" type="password" autocomplete="new-password" required />
          <button type="button" class="password-toggle" data-password-toggle="password-confirm">Show</button>
        </div>
      </label>

      <label class="checkbox terms">
        <input type="checkbox" name="user.attributes.termsAccepted" value="true" required />
        <span>I accept the terms and conditions.</span>
      </label>

      <button class="submit-button" type="submit">${msg("doRegister")}</button>
    </form>

    <p class="footer-link">
      <a href="${url.loginUrl}">${kcSanitize(msg("backToLogin"))?no_esc}</a>
    </p>
  </section>
</main>
</body>
</html>
