@carrito
Feature: Carrito de compras
  Como visitante de la tienda
  Quiero agregar productos a mi carrito
  Para revisar lo que voy a comprar y cuánto pagaré

  @positivo
  Scenario: Agregar varios productos desde el catálogo
    Given el visitante está en el catálogo de productos
    When agrega al carrito los productos con id 1 y 3 desde el catálogo
    Then el sistema confirma "Your product has been added to cart."
    When abre el carrito
    Then el carrito contiene los productos agregados con cantidad 1 y su precio

  @positivo
  Scenario: Agregar un producto con cantidad personalizada desde su detalle
    Given el visitante está en el detalle del producto con id 2
    When agrega 4 unidades del producto al carrito
    And abre el carrito
    Then el carrito muestra el producto con cantidad 4 y un total igual al precio por la cantidad
