package com.idat.qa.steps;

import com.idat.qa.models.Product;
import com.idat.qa.models.User;
import com.idat.qa.pages.CartPage;
import com.idat.qa.pages.OrderPlacedPage;
import com.idat.qa.pages.PaymentPage;
import com.idat.qa.utils.TestDataFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Pasos del checkout, el pago y la confirmación del pedido.
 */
public class CheckoutSteps {

    private final TestContext context;
    private PaymentPage paymentPage;
    private OrderPlacedPage orderPlacedPage;

    public CheckoutSteps(TestContext context) {
        this.context = context;
    }

    @When("continúa al checkout")
    public void proceedToCheckout() {
        context.setCheckoutPage(context.cartPage().proceedToCheckout());
    }

    @Then("la dirección de entrega muestra los datos del usuario")
    public void verifyDeliveryAddress() {
        User user = context.user();
        String deliveryAddress = context.checkoutPage().deliveryAddress();
        for (String expected : List.of(user.fullName(), user.address1(), user.city(), user.country(), user.mobileNumber())) {
            assertTrue(deliveryAddress.contains(expected),
                    "La dirección de entrega no contiene '" + expected + "'. Dirección mostrada:\n" + deliveryAddress);
        }
    }

    @Then("el resumen del pedido coincide con los productos agregados")
    public void verifyOrderSummary() {
        assertEquals(context.checkoutPage().items(), context.addedProductsAsCartItems(),
                "El resumen del pedido no coincide con el carrito");
    }

    @Then("el total del pedido es la suma de los precios de los productos")
    public void verifyOrderTotal() {
        int expectedTotal = context.addedProducts().stream().mapToInt(Product::price).sum();
        assertEquals(context.checkoutPage().totalAmount(), expectedTotal, "El total del pedido es incorrecto");
    }

    @When("realiza el pedido con el comentario {string}")
    public void placeOrder(String comment) {
        paymentPage = context.checkoutPage().addComment(comment).placeOrder();
    }

    @When("paga con una tarjeta válida")
    public void payWithValidCard() {
        orderPlacedPage = paymentPage.payAndConfirmOrder(TestDataFactory.validCard(context.user()));
    }

    @Then("se muestra la confirmación del pedido {string}")
    public void verifyOrderPlaced(String expectedTitle) {
        assertTrue(orderPlacedPage.title().equalsIgnoreCase(expectedTitle),
                "Título inesperado tras el pago: " + orderPlacedPage.title());
    }

    @Then("el mensaje de confirmación es {string}")
    public void verifyConfirmationMessage(String expectedMessage) {
        assertEquals(orderPlacedPage.confirmationMessage(), expectedMessage);
    }

    @When("intenta continuar al checkout")
    public void attemptCheckoutAsGuest() {
        context.cartPage().attemptCheckoutAsGuest();
    }

    @Then("el sistema muestra el aviso {string}")
    public void verifyCheckoutRequiresLogin(String expectedMessage) {
        CartPage cartPage = context.cartPage();
        assertTrue(cartPage.isCheckoutLoginModalDisplayed(), "No se mostró el aviso para iniciar sesión");
        String message = cartPage.checkoutModalMessage();
        context.log("Mensaje mostrado por el sistema: \"" + message + "\"");
        assertEquals(message, expectedMessage);
    }

    @Then("el visitante permanece en el carrito")
    public void verifyStillOnCart() {
        String url = context.cartPage().currentUrl();
        assertTrue(url.contains("/view_cart"), "El invitado accedió al checkout: " + url);
    }

    @Then("el enlace del aviso lleva a la página de login")
    public void verifyCheckoutModalLinksToLogin() {
        assertTrue(context.cartPage().goToLoginFromCheckoutModal().isLoginFormDisplayed(),
                "El enlace del aviso no llevó al formulario de login");
    }
}
