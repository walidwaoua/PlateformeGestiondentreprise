<!DOCTYPE html>
<html class="${properties.kcHtmlClass!}" lang="${lang!}">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>${msg("loginTitle",(realm.displayName!''))}</title>
  <link rel="icon" href="${url.resourcesPath}/img/favicon.ico" />
  <link href="${url.resourcesPath}/css/auth.css" rel="stylesheet" />
  <script defer src="${url.resourcesPath}/js/auth.js"></script>
</head>
<body>
<main class="auth-page">
  <section class="auth-brand" aria-hidden="true">
    <div>
      <p class="overline">Smart Enterprise</p>
      <h1>Secure Sign-In</h1>
      <p>Access your workspace with enterprise-grade identity and protection.</p>
    </div>
  </section>

  <section class="auth-card" aria-label="${msg("loginTitle",(realm.displayName!''))}">
    <header>
      <p class="overline">${realm.displayName!''}</p>
      <h2>${msg("doLogIn")}</h2>
      <p>${msg("loginAccountTitle")}</p>
    </header>

    <#if message?has_content>
      <div class="alert ${message.type!'info'}" role="alert">
        ${kcSanitize(message.summary)?no_esc}
      </div>
    </#if>

    <form id="kc-form-login" action="${url.loginAction}" method="post" novalidate>
      <label class="field" for="username">
        <span>${msg("usernameOrEmail")}</span>
        <input id="username" name="username" type="text" value="${(login.username!'')}" autofocus autocomplete="username" required />
      </label>

      <label class="field" for="password">
        <span>${msg("password")}</span>
        <div class="password-row">
          <input id="password" name="password" type="password" autocomplete="current-password" required />
          <button type="button" class="password-toggle" data-password-toggle="password">Show</button>
        </div>
      </label>

      <div class="inline-row">
        <#if realm.rememberMe && !usernameEditDisabled??>
          <label class="checkbox">
            <input id="rememberMe" name="rememberMe" type="checkbox" <#if login.rememberMe??>checked</#if> />
            <span>${msg("rememberMe")}</span>
          </label>
        </#if>
        <#if realm.resetPasswordAllowed>
          <a href="${url.loginResetCredentialsUrl}">${msg("doForgotPassword")}</a>
        </#if>
      </div>

      <button class="submit-button" id="kc-login" name="login" type="submit">${msg("doLogIn")}</button>
    </form>

    <#if realm.password && realm.registrationAllowed && !registrationDisabled??>
      <p class="footer-link">
        ${msg("noAccount")} <a href="${url.registrationUrl}">${msg("doRegister")}</a>
      </p>
    </#if>
  </section>
</main>
</body>
</html>
