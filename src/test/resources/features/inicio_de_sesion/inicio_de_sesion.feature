@login
Feature: Inicio de sesión
  Como cliente registrado
  Quiero iniciar y cerrar sesión de forma segura
  Para que solo yo pueda acceder a mi cuenta

  @positivo
  Scenario: Inicio y cierre de sesión con credenciales válidas
    Given existe un usuario registrado en la tienda
    When inicia sesión con su correo y contraseña
    Then el encabezado muestra su nombre como usuario conectado
    When cierra sesión
    Then se vuelve a mostrar el formulario de login
    And la sesión ya no está activa

  # En los datos, {correo registrado}, {correo no registrado} y {contraseña en mayúsculas}
  # se reemplazan en tiempo de ejecución por los datos del usuario creado para el escenario.
  @negativo
  Scenario Outline: Login rechazado con credenciales inválidas: <caso>
    Given existe un usuario registrado en la tienda
    When intenta iniciar sesión con el correo "<correo>" y la contraseña "<contraseña>"
    Then el sistema muestra el error de login "Your email or password is incorrect!"
    And la sesión no se inicia
    And permanece en la página de login

    Examples:
      | caso                                      | correo                 | contraseña                 |
      | Contraseña incorrecta                     | {correo registrado}    | ClaveIncorrecta#123        |
      | Correo no registrado                      | {correo no registrado} | Cualquier#123              |
      | Contraseña con distinto uso de mayúsculas | {correo registrado}    | {contraseña en mayúsculas} |
      | Inyección SQL en la contraseña            | {correo registrado}    | ' OR '1'='1                |

  @negativo
  Scenario Outline: Login bloqueado por la validación del formulario: <caso>
    Given el visitante está en la página de login
    When intenta iniciar sesión con el correo "<correo>" y la contraseña "<contraseña>"
    Then el navegador muestra un mensaje de validación en el campo <campo>
    And se sigue mostrando el formulario de login
    And la sesión no se inicia

    Examples:
      | caso                      | correo                | contraseña    | campo      |
      | Correo vacío              |                       | Cualquier#123 | correo     |
      | Contraseña vacía          | qa.tester@example.com |               | contraseña |
      | Correo sin formato válido | correo-sin-arroba     | Cualquier#123 | correo     |
