@compra @e2e
Feature: Flujo de compra de punta a punta
  Como cliente de la tienda
  Quiero registrarme, iniciar sesión, armar mi carrito y pagar
  Para recibir la confirmación de mi pedido

  Scenario: Compra completa desde el registro hasta la confirmación del pedido
    Given el visitante está en la página de inicio
    When se registra con un correo nuevo y completa todos los datos de la cuenta
    Then se muestra la confirmación de cuenta "Account Created!"
    And al continuar queda autenticado con su nombre de usuario
    When cierra sesión
    Then la sesión ya no está activa
    When inicia sesión con su correo y contraseña
    Then el encabezado muestra su nombre como usuario conectado
    When agrega al carrito los productos con id 1 y 2 desde el catálogo
    And abre el carrito
    Then el carrito contiene los productos agregados con cantidad 1 y su precio
    When continúa al checkout
    Then la dirección de entrega muestra los datos del usuario
    And el resumen del pedido coincide con los productos agregados
    And el total del pedido es la suma de los precios de los productos
    When realiza el pedido con el comentario "Pedido generado por la automatización E2E - IDAT Calidad de Software"
    And paga con una tarjeta válida
    Then se muestra la confirmación del pedido "Order Placed!"
    And el mensaje de confirmación es "Congratulations! Your order has been confirmed!"
    When elimina su cuenta
    Then se muestra la confirmación de eliminación "Account Deleted!"
