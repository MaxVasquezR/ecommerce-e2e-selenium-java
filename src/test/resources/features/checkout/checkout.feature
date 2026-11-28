@checkout
Feature: Checkout
  Como tienda en línea
  Quiero que solo los usuarios con sesión iniciada puedan pagar
  Para asociar cada pedido a una cuenta

  @negativo
  Scenario: Checkout bloqueado para un usuario sin sesión iniciada
    Given el visitante está en el catálogo de productos
    When agrega al carrito el producto con id 1 sin iniciar sesión
    And abre el carrito
    And intenta continuar al checkout
    Then el sistema muestra el aviso "Register / Login account to proceed on checkout."
    And el visitante permanece en el carrito
    And el enlace del aviso lleva a la página de login
