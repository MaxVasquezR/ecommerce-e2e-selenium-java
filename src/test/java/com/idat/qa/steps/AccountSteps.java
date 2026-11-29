package com.idat.qa.steps;

import com.idat.qa.api.AccountApiClient;
import com.idat.qa.components.HeaderComponent;
import com.idat.qa.models.User;
import com.idat.qa.pages.AccountCreatedPage;
import com.idat.qa.pages.AccountInformationPage;
import com.idat.qa.pages.HomePage;
import com.idat.qa.pages.LoginPage;
import com.idat.qa.utils.TestDataFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Pasos de registro, inicio y cierre de sesión, y eliminación de la cuenta.
 */
public class AccountSteps {

    private final TestContext context;
    private LoginPage loginPage;
    private AccountCreatedPage accountCreatedPage;
    private String accountDeletedTitle;

    public AccountSteps(TestContext context) {
        this.context = context;
    }

    @Given("el visitante está en la página de inicio")
    public void openHomePage() {
        new HomePage(context.driver()).open();
    }

    @Given("el visitante está en la página de login")
    public void openLoginPage() {
        loginPage = new LoginPage(context.driver()).open();
    }

    @Given("existe un usuario registrado en la tienda")
    public void createRegisteredUser() {
        User user = TestDataFactory.newUser();
        context.setUser(user);
        AccountApiClient.createAccount(user);
        context.log("Usuario creado vía API: " + user.email());
    }

    @When("se registra con un correo nuevo y completa todos los datos de la cuenta")
    public void registerNewUser() {
        User user = TestDataFactory.newUser();
        context.setUser(user);
        context.log("Correo del nuevo usuario: " + user.email());

        AccountInformationPage accountInformation = new HomePage(context.driver()).header()
                .goToSignupLogin()
                .startSignup(user.name(), user.email());
        assertEquals(accountInformation.prefilledName(), user.name(), "El nombre del registro inicial no se conservó");
        assertEquals(accountInformation.prefilledEmail(), user.email(), "El correo del registro inicial no se conservó");
        accountCreatedPage = accountInformation.fillAccountDetails(user).createAccount();
    }

    @Then("se muestra la confirmación de cuenta {string}")
    public void verifyAccountCreated(String expectedTitle) {
        assertTrue(accountCreatedPage.title().equalsIgnoreCase(expectedTitle),
                "Título inesperado tras crear la cuenta: " + accountCreatedPage.title());
    }

    @Then("al continuar queda autenticado con su nombre de usuario")
    public void continueAsLoggedInUser() {
        HomePage home = accountCreatedPage.continueToHome();
        assertEquals(home.header().loggedInUsername(), context.user().name(), "El usuario no quedó autenticado tras el registro");
    }

    @When("otra persona intenta registrarse con el mismo correo")
    public void attemptSignupWithExistingEmail() {
        loginPage = new LoginPage(context.driver()).open().attemptSignup("Otro Usuario", context.user().email());
    }

    @Then("el sistema muestra el error de registro {string}")
    public void verifySignupError(String expectedMessage) {
        String errorMessage = loginPage.signupErrorMessage();
        context.log("Mensaje mostrado por el sistema: \"" + errorMessage + "\"");
        assertEquals(errorMessage, expectedMessage);
    }

    @Then("el sistema no avanza al formulario de datos de la cuenta")
    public void verifySignupWasBlocked() {
        assertTrue(loginPage.isLoginFormDisplayed(), "El sistema avanzó al formulario de cuenta con un correo duplicado");
    }

    @When("inicia sesión con su correo y contraseña")
    public void loginWithValidCredentials() {
        new LoginPage(context.driver()).open().loginAs(context.user().email(), context.user().password());
    }

    @Then("el encabezado muestra su nombre como usuario conectado")
    public void verifyLoggedInUser() {
        assertEquals(new HeaderComponent(context.driver()).loggedInUsername(), context.user().name(),
                "El encabezado no muestra al usuario autenticado");
    }

    @When("cierra sesión")
    public void logout() {
        loginPage = new HeaderComponent(context.driver()).logout();
    }

    @Then("se vuelve a mostrar el formulario de login")
    public void verifyLoginFormIsDisplayedAgain() {
        assertTrue(loginPage.isLoginFormDisplayed(), "No se volvió a mostrar el formulario de login");
    }

    @Then("la sesión ya no está activa")
    public void verifySessionIsClosed() {
        assertFalse(new HeaderComponent(context.driver()).isUserLoggedIn(), "La sesión sigue activa después del logout");
    }

    /**
     * Los datos del Examples pueden usar marcadores que se reemplazan por datos generados en el escenario:
     * {correo registrado}, {correo no registrado} y {contraseña en mayúsculas}.
     */
    @When("intenta iniciar sesión con el correo {string} y la contraseña {string}")
    public void attemptLogin(String email, String password) {
        String actualEmail = resolve(email);
        String actualPassword = resolve(password);
        if (loginPage == null) {
            loginPage = new LoginPage(context.driver()).open();
        }
        context.log("Correo usado: \"" + actualEmail + "\"");
        loginPage.attemptLogin(actualEmail, actualPassword);
    }

    @Then("el sistema muestra el error de login {string}")
    public void verifyLoginError(String expectedMessage) {
        String errorMessage = loginPage.loginErrorMessage();
        context.log("Mensaje mostrado por el sistema: \"" + errorMessage + "\"");
        assertEquals(errorMessage, expectedMessage, "El mensaje de error no es el esperado");
    }

    @Then("el navegador muestra un mensaje de validación en el campo {word}")
    public void verifyBrowserValidation(String field) {
        String validationMessage = "correo".equals(field)
                ? loginPage.loginEmailValidationMessage()
                : loginPage.loginPasswordValidationMessage();
        context.log("Mensaje de validación del navegador: \"" + validationMessage + "\"");
        assertFalse(validationMessage.isBlank(), "El navegador no mostró validación para el campo " + field);
    }

    @Then("se sigue mostrando el formulario de login")
    public void verifyLoginFormIsStillDisplayed() {
        assertTrue(loginPage.isLoginFormDisplayed(), "El formulario de login ya no se muestra");
    }

    @Then("la sesión no se inicia")
    public void verifyUserIsNotLoggedIn() {
        assertFalse(loginPage.header().isUserLoggedIn(), "El sistema permitió el acceso");
    }

    @Then("permanece en la página de login")
    public void verifyStillOnLoginPage() {
        assertTrue(loginPage.currentUrl().contains("/login"), "Se abandonó la página de login: " + loginPage.currentUrl());
    }

    @When("elimina su cuenta")
    public void deleteAccount() {
        accountDeletedTitle = new HeaderComponent(context.driver()).deleteAccount().title();
    }

    @Then("se muestra la confirmación de eliminación {string}")
    public void verifyAccountDeleted(String expectedTitle) {
        assertTrue(accountDeletedTitle.equalsIgnoreCase(expectedTitle),
                "Título inesperado al eliminar la cuenta: " + accountDeletedTitle);
    }

    private String resolve(String value) {
        return switch (value) {
            case "{correo registrado}" -> context.user().email();
            case "{correo no registrado}" -> TestDataFactory.unregisteredEmail();
            case "{contraseña en mayúsculas}" -> context.user().password().toUpperCase();
            default -> value;
        };
    }
}
