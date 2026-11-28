package com.idat.qa.steps;

import com.idat.qa.components.AddedToCartModal;
import com.idat.qa.driver.DriverManager;
import com.idat.qa.models.CartItem;
import com.idat.qa.models.Product;
import com.idat.qa.models.User;
import com.idat.qa.pages.CartPage;
import com.idat.qa.pages.CheckoutPage;
import com.idat.qa.pages.ProductsPage;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado compartido entre las clases de steps durante UN escenario.
 * <p>
 * PicoContainer (cucumber-picocontainer) crea una instancia nueva por escenario y la inyecta en el
 * constructor de cada clase de steps, así que los datos de un escenario nunca pasan al siguiente.
 */
public class TestContext {

    private Scenario scenario;
    private User user;
    private final List<User> usersToDelete = new ArrayList<>();

    private ProductsPage productsPage;
    private final List<Product> addedProducts = new ArrayList<>();
    private String firstAddedToCartMessage;
    private AddedToCartModal lastAddedToCartModal;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;

    public WebDriver driver() {
        return DriverManager.getDriver();
    }

    /** Escribe un mensaje en la consola y en el reporte de Serenity (aparece entre los pasos del escenario). */
    public void log(String message) {
        scenario.log(message);
    }

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    public User user() {
        if (user == null) {
            throw new IllegalStateException("El escenario no tiene un usuario: falta un paso que lo cree o lo registre");
        }
        return user;
    }

    /** Usuario principal del escenario. Se elimina por API al terminar, aunque el escenario falle. */
    public void setUser(User user) {
        this.user = user;
        usersToDelete.add(user);
    }

    public List<User> usersToDelete() {
        return usersToDelete;
    }

    public ProductsPage productsPage() {
        return productsPage;
    }

    public void setProductsPage(ProductsPage productsPage) {
        this.productsPage = productsPage;
    }

    public List<Product> addedProducts() {
        return addedProducts;
    }

    /** Lo que debe mostrar el carrito (y el resumen del checkout) si cada producto se agregó una sola vez. */
    public List<CartItem> addedProductsAsCartItems() {
        return addedProducts.stream()
                .map(product -> new CartItem(product.name(), product.price(), 1, product.price()))
                .toList();
    }

    public String firstAddedToCartMessage() {
        return firstAddedToCartMessage;
    }

    public AddedToCartModal lastAddedToCartModal() {
        return lastAddedToCartModal;
    }

    public void productAddedToCart(Product product, AddedToCartModal modal) {
        addedProducts.add(product);
        if (firstAddedToCartMessage == null) {
            firstAddedToCartMessage = modal.message();
        }
        lastAddedToCartModal = modal;
    }

    public CartPage cartPage() {
        return cartPage;
    }

    public void setCartPage(CartPage cartPage) {
        this.cartPage = cartPage;
    }

    public CheckoutPage checkoutPage() {
        return checkoutPage;
    }

    public void setCheckoutPage(CheckoutPage checkoutPage) {
        this.checkoutPage = checkoutPage;
    }
}
