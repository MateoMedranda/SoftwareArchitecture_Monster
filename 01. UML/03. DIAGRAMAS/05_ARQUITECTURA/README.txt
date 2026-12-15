ARQUITECTURA DE TICKETPREMIUM Y FEDFUTBOL

La solución está compuesta por dos aplicaciones Java RESTful empaquetadas como
WAR y ejecutadas en Payara: FedFutbol expone partidos, localidades y
disponibilidad; TicketPrem expone catálogo, clientes, compras, facturación,
crédito, reportes y mashups. Ambos servicios usan Jakarta EE 11, JAX-RS, CDI,
JPA y MySQL en la base unificada `defaultdb`.

Los clientes web, móvil, escritorio y consola consumen las APIs mediante
HTTP/JSON. Los modelos conservan las capas Modelo, Servicio/Controlador,
Persistencia y Consumidores, junto con los colores y configuraciones del
diagrama original. Las imágenes pueden insertarse posteriormente desde
PowerDesigner.
