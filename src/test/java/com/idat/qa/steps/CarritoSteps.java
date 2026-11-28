package com.idat.qa.steps;

import com.idat.qa.components.AddedToCartModal;
import com.idat.qa.models.CartItem;
import com.idat.qa.models.Product;
import com.idat.qa.pages.ProductDetailPage;
import com.idat.qa.pages.ProductsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;

/**
 * Pasos del catálogo de productos y del carrito.
 */
public class CarritoSteps {

    private final TestContext context;
    private ProductDetailPage productDetailPage;

    public CarritoSteps(TestContext context) {
        this.context = context;
    }

    @Given("el visitante está en el catálogo de productos")
    public void openProductsPage() {
        context.setProductsPage(new ProductsPage(context.driver()).open());
    }

    @When("agrega al carrito los productos con id {int} y {int} desde el catálogo")
    public void addTwoProductsFromCatalog(int firstProductId, int secondProductId) {
        ProductsPage productsPage = productsPage();
        addProduct(productsPage, firstProductId);
        context.lastAddedToCartModal().continueShopping();
        addProduct(productsPage, secondProductId);
    }

    @When("agrega al carrito el producto con id {int} sin iniciar sesión")
    public void addProductAsGuest(int productId) {
        addProduct(productsPage(), productId);
    }

    @Then("el sistema confirma {string}")
    public void verifyAddedToCartMessage(String expectedMessage) {
        assertEquals(context.firstAddedToCartMessage(), expectedMessage);
    }

    @Given("el visitante está en el detalle del producto con id {int}")
    public void openProductDetail(int productId) {
        productDetailPage = new ProductsPage(context.driver()).open().openProductDetail(productId);
    }

    @When("agrega {int} unidades del producto al carrito")
    public void addProductWithQuantity(int quantity) {
        Product product = productDetailPage.productInfo();
        AddedToCartModal modal = productDetailPage.setQuantity(quantity).addToCart();
        context.productAddedToCart(product, modal);
        context.log(quantity + " unidades de '" + product.name() + "' (Rs. " + product.price() + " c/u)");
    }

    @When("abre el carrito")
    public void openCart() {
        context.setCartPage(context.lastAddedToCartModal().viewCart());
    }

    @Then("el carrito contiene los productos agregados con cantidad 1 y su precio")
    public void verifyCartContainsAddedProducts() {
        assertEquals(context.cartPage().items(), context.addedProductsAsCartItems(),
                "El contenido del carrito no coincide con los productos agregados");
    }

    @Then("el carrito muestra el producto con cantidad {int} y un total igual al precio por la cantidad")
    public void verifyCartQuantityAndTotal(int quantity) {
        Product product = context.addedProducts().get(0);
        assertEquals(context.cartPage().items(),
                List.of(new CartItem(product.name(), product.price(), quantity, product.price() * quantity)),
                "La cantidad o el total del producto en el carrito es incorrecto");
    }

    private ProductsPage productsPage() {
        if (context.productsPage() == null) {
            context.setProductsPage(new ProductsPage(context.driver()).open());
        }
        return context.productsPage();
    }

    private void addProduct(ProductsPage productsPage, int productId) {
        Product product = productsPage.productInfo(productId);
        context.productAddedToCart(product, productsPage.addToCart(productId));
        context.log("Producto agregado: '" + product.name() + "' (Rs. " + product.price() + ")");
    }
}
