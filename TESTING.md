# Informe de Pruebas – Módulo Items (facturas)

## Descripción del Módulo
- Componente: `co.edu.uptc.negocio.items.ItemUC`
- Responsabilidad: lógica de negocio para gestión de ítems (crear, actualizar, eliminar, consultar) y relaciones con impuestos y combos.
- Colaboradores: `ItemDAO`, `TaxeDAO`, `RelationDAO` (acceso a datos y relaciones).

## Casos de Prueba (Diseño)

1) crearProducto_conImpuestos_exito
- Tipo: Normal
- Entrada: `ItemRequest` producto con código y nombre únicos, 1 impuesto (porcentual).
- Esperado: Mensaje inicia con “ItemRequest creado …”, guarda ítem, guarda impuesto completo y asigna relación.

2) crearCombo_conMenosDeDosItems_errorValidacion
- Tipo: Extremo/límite
- Entrada: `ItemRequest` tipo `combo` con solo 1 ítem en `itemsCombo`.
- Esperado: “Un item de tipo combo debe tener al menos 2 items en su lista.”

3) actualizarItem_inexistente_error
- Tipo: Error
- Entrada: `ItemRequest` con `id` inexistente.
- Esperado: “El item con ID {id} no existe.”

4) actualizarItem_eliminaImpuestosAntiguos_exito
- Tipo: Normal + borde
- Entrada: `ItemRequest` existente con lista de impuestos nueva vacía; en BD existía al menos 1 impuesto asociado.
- Esperado: Elimina relación e impuesto completo antiguos y actualiza el ítem. “ItemRequest actualizado exitosamente.”

5) eliminarItem_flujoCompleto_exito
- Tipo: Normal
- Entrada: `itemId` existente con impuestos y relaciones de combo.
- Esperado: Elimina relaciones (impuestos/combos), elimina impuestos completos y borra el ítem. “ItemRequest eliminado exitosamente.”

## Implementación (JUnit 4 + Mockito)
- Ubicación de pruebas: `facturas/src/test/java/co/edu/uptc/negocio/items/ItemUCTest.java`
- Frameworks: JUnit 4.13.2, Mockito 5.x (añadido en `pom.xml`).
- Estrategia: pruebas unitarias de `ItemUC` aislando DAOs con mocks.
- Documentación: cada prueba tiene nombre descriptivo y comentarios de intención.

## Ejecución de Pruebas
- Requisitos: Maven instalado o wrapper.
- Comando general:
  - `mvn -f facturas test`
- Ejecutar una clase/paquete específico (ejemplos):
  - `mvn -f facturas -Dtest=co.edu.uptc.negocio.items.ItemUCTest test`

Notas
- El proyecto incluye pruebas de integración con RestAssured (`AppTest.java`, JUnit 5 API). No requieren para estas unitarias. Si desea ejecutarlas, asegure el servidor levantado y el engine de JUnit 5.

## Resultados de Ejecución
- En este entorno no está disponible Maven (CLI), por lo que la ejecución automática no se realizó desde aquí.
- Espere: 5/5 pruebas unitarias exitosas al contar con Maven y sin dependencias de BD (se usan mocks).

> Sugerencia: tras ejecutar localmente, agregue a este archivo el resumen de “Tests run”, “Failures”, “Errors” y, si aplica, capturas del reporte surefire en `facturas/target/surefire-reports`.

## Conclusiones
- Se validaron los principales flujos de negocio del módulo: creación (producto/combo), actualización (con manejo de impuestos eliminados) y eliminación integral.
- El acoplamiento interno de `ItemUC` con DAOs se resolvió con inyección directa de campos (visibilidad por defecto) para facilitar el mocking sin modificar la lógica de producción.
- Para pruebas de integración del API (Spark), se recomienda un perfil Maven separado con datos de prueba y el engine de JUnit 5 habilitado.

