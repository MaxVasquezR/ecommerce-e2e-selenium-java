@registro
Feature: Registro de usuario
  Como visitante de la tienda
  Quiero crear una cuenta con mis datos
  Para poder comprar sin volver a ingresarlos

  @positivo
  Scenario: Registro de un usuario nuevo con todos los datos de la cuenta
    Given el visitante está en la página de inicio
    When se registra con un correo nuevo y completa todos los datos de la cuenta
    Then se muestra la confirmación de cuenta "Account Created!"
    And al continuar queda autenticado con su nombre de usuario

  @negativo
  Scenario: Registro rechazado con un correo ya registrado
    Given existe un usuario registrado en la tienda
    When otra persona intenta registrarse con el mismo correo
    Then el sistema muestra el error de registro "Email Address already exist!"
    And el sistema no avanza al formulario de datos de la cuenta
