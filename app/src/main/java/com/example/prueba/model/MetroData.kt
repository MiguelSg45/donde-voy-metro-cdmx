package com.example.prueba.model

/** Datos del Metro CDMX (mismas coordenadas que tenías en MainActivity). */
object MetroData {

    val lineas: List<LineaMetro> = listOf(
        LineaMetro(
            id = "1",
            color = "#E91E8C",
            estaciones = listOf(
                Estacion("Observatorio", 19.398222, -99.200422, "Línea 1"),
                Estacion("Tacubaya", 19.402533, -99.187754, "Línea 1 · 7 · 9"),
                Estacion("Juanacatlán", 19.412961, -99.18199, "Línea 1"),
                Estacion("Chapultepec", 19.420681, -99.176838, "Línea 1"),
                Estacion("Insurgentes", 19.423578, -99.163319, "Línea 1"),
                Estacion("Cuauhtémoc", 19.425644, -99.154583, "Línea 1"),
                Estacion("Balderas", 19.427096, -99.148967, "Línea 1 · 3"),
                Estacion("Salto del Agua", 19.426828, -99.143398, "Línea 1 · 8"),
                Estacion("Isabel la Católica", 19.426317, -99.137841, "Línea 1"),
                Estacion("Pino Suárez", 19.425895, -99.132999, "Línea 1 · 2"),
                Estacion("Merced", 19.425384, -99.124714, "Línea 1"),
                Estacion("Candelaria", 19.42953, -99.120911, "Línea 1 · 4"),
                Estacion("San Lázaro", 19.431925, -99.113781, "Línea 1 · B"),
                Estacion("Moctezuma", 19.426418, -99.109828, "Línea 1"),
                Estacion("Balbuena", 19.423079, -99.102404, "Línea 1"),
                Estacion("Blvd. Puerto Aéreo", 19.419821, -99.096326, "Línea 1"),
                Estacion("Gómez Farías", 19.416366, -99.090629, "Línea 1"),
                Estacion("Zaragoza", 19.412025, -99.082716, "Línea 1"),
                Estacion("Pantitlán", 19.415197, -99.074498, "Línea 1 · 5 · 9 · A")
            )
        ),
        LineaMetro(
            id = "2",
            color = "#1565C0",
            estaciones = listOf(
                Estacion("Cuatro Caminos", 19.459956, -99.215802, "Línea 2"),
                Estacion("Panteones", 19.458611, -99.1869, "Línea 2"),
                Estacion("Tacuba", 19.458813, -99.187145, "Línea 2 · 7"),
                Estacion("Cuitláhuac", 19.457164, -99.18147, "Línea 2"),
                Estacion("Popotla", 19.45284, -99.175459, "Línea 2"),
                Estacion("Colegio Militar", 19.44919, -99.171894, "Línea 2"),
                Estacion("Normal", 19.444591, -99.167353, "Línea 2"),
                Estacion("San Cosme", 19.441873, -99.160193, "Línea 2"),
                Estacion("Revolución", 19.439174, -99.154229, "Línea 2"),
                Estacion("Hidalgo", 19.437386, -99.146663, "Línea 2 · 3"),
                Estacion("Bellas Artes", 19.436142, -99.140646, "Línea 2 · 8"),
                Estacion("Allende", 19.43553, -99.137135, "Línea 2"),
                Estacion("Zócalo", 19.432482, -99.132246, "Línea 2"),
                Estacion("Pino Suárez", 19.425827, -99.133002, "Línea 1 · 2"),
                Estacion("San Antonio Abad", 19.4176, -99.1328, "Línea 2"),
                Estacion("Chabacano", 19.4113, -99.1301, "Línea 2 · 8 · 9"),
                Estacion("Viaducto", 19.4041, -99.1269, "Línea 2"),
                Estacion("Xola", 19.398, -99.1269, "Línea 2"),
                Estacion("Villa de Cortés", 19.3921, -99.1269, "Línea 2"),
                Estacion("Nativitas", 19.3862, -99.1269, "Línea 2"),
                Estacion("Portales", 19.3803, -99.1269, "Línea 2"),
                Estacion("Ermita", 19.3744, -99.1269, "Línea 2 · 12"),
                Estacion("General Anaya", 19.3685, -99.1269, "Línea 2"),
                Estacion("Tasqueña", 19.3621, -99.1269, "Línea 2")
            )
        ),
        LineaMetro(
            id = "3",
            color = "#558B2F",
            estaciones = listOf(
                Estacion("Indios Verdes", 19.5015, -99.1182, "Línea 3"),
                Estacion("Dep. 18 de Marzo", 19.4903, -99.1182, "Línea 3"),
                Estacion("Potrero", 19.4821, -99.1182, "Línea 3"),
                Estacion("La Raza", 19.4745, -99.1182, "Línea 3 · 5"),
                Estacion("Tlatelolco", 19.453, -99.1369, "Línea 3"),
                Estacion("Guerrero", 19.4441, -99.1436, "Línea 3 · B"),
                Estacion("Hidalgo", 19.4342, -99.1477, "Línea 2 · 3"),
                Estacion("Juárez", 19.4297, -99.1497, "Línea 3"),
                Estacion("Balderas", 19.4254, -99.1508, "Línea 1 · 3"),
                Estacion("Niños Héroes", 19.4188, -99.1491, "Línea 3"),
                Estacion("Hospital General", 19.4089, -99.1568, "Línea 3"),
                Estacion("Centro Médico", 19.4098, -99.1614, "Línea 3 · 9"),
                Estacion("Etiopía", 19.4023, -99.1614, "Línea 3"),
                Estacion("Eugenia", 19.3926, -99.1614, "Línea 3"),
                Estacion("División del Norte", 19.3807, -99.1614, "Línea 3"),
                Estacion("Zapata", 19.3734, -99.1614, "Línea 3 · 12"),
                Estacion("Coyoacán", 19.3659, -99.1614, "Línea 3"),
                Estacion("Viveros", 19.3536, -99.1614, "Línea 3"),
                Estacion("M.A. de Quevedo", 19.3479, -99.1692, "Línea 3"),
                Estacion("Copilco", 19.3394, -99.1765, "Línea 3"),
                Estacion("Universidad", 19.3296, -99.1849, "Línea 3")
            )
        ),
        LineaMetro(
            id = "7",
            color = "#FB8C00",
            estaciones = listOf(
                Estacion("El Rosario", 19.5119, -99.201, "Línea 6 · 7"),
                Estacion("Aquiles Serdán", 19.5001, -99.198, "Línea 7"),
                Estacion("Camarones", 19.4895, -99.1927, "Línea 7"),
                Estacion("Refinería", 19.4791, -99.189, "Línea 7"),
                Estacion("Tacuba", 19.4686, -99.1826, "Línea 2 · 7"),
                Estacion("San Joaquín", 19.4436, -99.1899, "Línea 7"),
                Estacion("Polanco", 19.4326, -99.1954, "Línea 7"),
                Estacion("Auditorio", 19.4253, -99.1997, "Línea 7"),
                Estacion("Constituyentes", 19.4203, -99.1936, "Línea 7"),
                Estacion("Tacubaya", 19.4009, -99.1807, "Línea 1 · 7 · 9"),
                Estacion("San Pedro de los Pinos", 19.3961, -99.182, "Línea 7"),
                Estacion("San Antonio", 19.3901, -99.1895, "Línea 7"),
                Estacion("Mixcoac", 19.3821, -99.1934, "Línea 7 · 12"),
                Estacion("Insurgentes Sur", 19.3745, -99.1831, "Línea 7"),
                Estacion("Barranca del Muerto", 19.3677, -99.1932, "Línea 7")
            )
        ),
        LineaMetro(
            id = "4",
            color = "#00BCD4",
            estaciones = listOf(
                Estacion("Martín Carrera", 19.4898, -99.1069, "Línea 4 · 6"),
                Estacion("Talismán", 19.4826, -99.1069, "Línea 4"),
                Estacion("Bondojito", 19.4757, -99.1069, "Línea 4"),
                Estacion("Consulado", 19.4686, -99.1109, "Línea 4 · 5"),
                Estacion("Canal del Norte", 19.4481, -99.12, "Línea 4"),
                Estacion("Morelos", 19.4353, -99.1284, "Línea 4 · B"),
                Estacion("Candelaria", 19.4248, -99.1155, "Línea 1 · 4"),
                Estacion("Fray Servando", 19.4188, -99.123, "Línea 4"),
                Estacion("Jamaica", 19.4098, -99.1155, "Línea 4 · 9"),
                Estacion("Santa Anita", 19.4023, -99.1069, "Línea 4 · 8")
            )
        ),
        LineaMetro(
            id = "5",
            color = "#FFD600",
            estaciones = listOf(
                Estacion("Politécnico", 19.5015, -99.1277, "Línea 5"),
                Estacion("Instituto del Petróleo", 19.4927, -99.1277, "Línea 5 · 6"),
                Estacion("Autobuses del Norte", 19.4843, -99.1277, "Línea 5"),
                Estacion("La Raza", 19.4745, -99.1182, "Línea 3 · 5"),
                Estacion("Misterios", 19.4636, -99.1277, "Línea 5"),
                Estacion("Valle Gómez", 19.4565, -99.1277, "Línea 5"),
                Estacion("Consulado", 19.4686, -99.1109, "Línea 4 · 5"),
                Estacion("Eduardo Molina", 19.4609, -99.0989, "Línea 5"),
                Estacion("Aragón", 19.4609, -99.085, "Línea 5"),
                Estacion("Oceanía", 19.445657, -99.086922, "Línea 5 · B"),
                Estacion("Terminal Aérea", 19.4395, -99.073, "Línea 5"),
                Estacion("Hangares", 19.4292, -99.073, "Línea 5"),
                Estacion("Pantitlán", 19.4158, -99.0523, "Línea 1 · 5 · 9 · A")
            )
        ),
        LineaMetro(
            id = "6",
            color = "#F44336",
            estaciones = listOf(
                Estacion("El Rosario", 19.5119, -99.201, "Línea 6 · 7"),
                Estacion("Tezozómoc", 19.5053, -99.1869, "Línea 6"),
                Estacion("Azcapotzalco", 19.4968, -99.1869, "Línea 6"),
                Estacion("Ferrería", 19.4868, -99.173, "Línea 6"),
                Estacion("Norte 45", 19.4791, -99.1614, "Línea 6"),
                Estacion("Vallejo", 19.4714, -99.1497, "Línea 6"),
                Estacion("Instituto del Petróleo", 19.4927, -99.1277, "Línea 5 · 6"),
                Estacion("La Villa-Basílica", 19.4775, -99.1182, "Línea 6"),
                Estacion("Martín Carrera", 19.4898, -99.1069, "Línea 4 · 6")
            )
        ),
        LineaMetro(
            id = "8",
            color = "#2E7D32",
            estaciones = listOf(
                Estacion("Garibaldi", 19.4395, -99.1436, "Línea 8 · B"),
                Estacion("Bellas Artes", 19.4353, -99.1411, "Línea 2 · 8"),
                Estacion("Salto del Agua", 19.4237, -99.1452, "Línea 1 · 8"),
                Estacion("Doctores", 19.4143, -99.1452, "Línea 8"),
                Estacion("Obrera", 19.4098, -99.137, "Línea 8"),
                Estacion("Chabacano", 19.4113, -99.1301, "Línea 2 · 8 · 9"),
                Estacion("La Viga", 19.4023, -99.1155, "Línea 8"),
                Estacion("Santa Anita", 19.4023, -99.1069, "Línea 4 · 8"),
                Estacion("Iztacalco", 19.3939, -99.1027, "Línea 8"),
                Estacion("Apatlaco", 19.3857, -99.1027, "Línea 8"),
                Estacion("Aculco", 19.3775, -99.1027, "Línea 8"),
                Estacion("Escuadrón 201", 19.3693, -99.1027, "Línea 8"),
                Estacion("Atlalilco", 19.355, -99.1155, "Línea 8 · 12"),
                Estacion("Iztapalapa", 19.355, -99.088, "Línea 8"),
                Estacion("Cerro de la Estrella", 19.3418, -99.088, "Línea 8"),
                Estacion("UAM-I", 19.3296, -99.088, "Línea 8"),
                Estacion("Constitución de 1917", 19.3143, -99.0722, "Línea 8")
            )
        ),
        LineaMetro(
            id = "9",
            color = "#795548",
            estaciones = listOf(
                Estacion("Tacubaya", 19.4009, -99.1807, "Línea 1 · 7 · 9"),
                Estacion("Patriotismo", 19.4023, -99.168, "Línea 9"),
                Estacion("Chilpancingo", 19.4023, -99.1564, "Línea 9"),
                Estacion("Centro Médico", 19.4098, -99.1614, "Línea 3 · 9"),
                Estacion("Lázaro Cárdenas", 19.4098, -99.1452, "Línea 9"),
                Estacion("Chabacano", 19.4113, -99.1301, "Línea 2 · 8 · 9"),
                Estacion("Jamaica", 19.4098, -99.1155, "Línea 4 · 9"),
                Estacion("Mixiuhca", 19.4098, -99.1027, "Línea 9"),
                Estacion("Velódromo", 19.4098, -99.0927, "Línea 9"),
                Estacion("Ciudad Deportiva", 19.4098, -99.0796, "Línea 9"),
                Estacion("Puebla", 19.4158, -99.0671, "Línea 9"),
                Estacion("Pantitlán", 19.4158, -99.0523, "Línea 1 · 5 · 9 · A")
            )
        ),
        LineaMetro(
            id = "12",
            color = "#F9A825",
            estaciones = listOf(
                Estacion("Mixcoac", 19.3821, -99.1934, "Línea 7 · 12"),
                Estacion("Insurgentes Sur", 19.3716, -99.182, "Línea 12"),
                Estacion("Hospital 20 Nov.", 19.3694, -99.1677, "Línea 12"),
                Estacion("Parque de los Venados", 19.3694, -99.1564, "Línea 12"),
                Estacion("Zapata", 19.3734, -99.1614, "Línea 3 · 12"),
                Estacion("Mexicaltzingo", 19.368, -99.1452, "Línea 12"),
                Estacion("Ermita", 19.3744, -99.1269, "Línea 2 · 12"),
                Estacion("Eje Central", 19.3666, -99.1344, "Línea 12"),
                Estacion("Atlalilco", 19.355, -99.1155, "Línea 8 · 12"),
                Estacion("Culhuacán", 19.3418, -99.1155, "Línea 12"),
                Estacion("San Andrés Tomatlán", 19.3296, -99.1069, "Línea 12"),
                Estacion("Lomas Estrella", 19.3143, -99.0927, "Línea 12"),
                Estacion("Calle 11", 19.2989, -99.0722, "Línea 12"),
                Estacion("Periférico Oriente", 19.2989, -99.0523, "Línea 12"),
                Estacion("Tláhuac", 19.2989, -99.0341, "Línea 12")
            )
        ),
        LineaMetro(
            id = "A",
            color = "#7B1FA2",
            estaciones = listOf(
                Estacion("Pantitlán", 19.415222, -99.074498, "Línea 1 · 5 · 9 · A"),
                Estacion("Agrícola Oriental", 19.40439, -99.06954, "Línea A"),
                Estacion("Canal de San Juan", 19.398733, -99.059432, "Línea A"),
                Estacion("Tepalcates", 19.391249, -99.046351, "Línea A"),
                Estacion("Guelatao", 19.385099, -99.035614, "Línea A"),
                Estacion("Peñón Viejo", 19.373252, -99.017049, "Línea A"),
                Estacion("Acatitla", 19.364646, -99.005643, "Línea A"),
                Estacion("Santa Marta", 19.360258, -98.995209, "Línea A"),
                Estacion("Los Reyes", 19.359001, -98.976873, "Línea A"),
                Estacion("La Paz", 19.350503, -98.96093, "Línea A")
            )
        ),
        LineaMetro(
            id = "B",
            color = "#8BC34A",
            estaciones = listOf(
                Estacion("Buenavista", 19.4475, -99.1503, "Línea B"),
                Estacion("Guerrero", 19.4441, -99.1436, "Línea 3 · B"),
                Estacion("Garibaldi", 19.4395, -99.1436, "Línea 8 · B"),
                Estacion("Lagunilla", 19.443264, -99.131838, "Línea B"),
                Estacion("Tepito", 19.442766, -99.124175, "Línea B"),
                Estacion("Morelos", 19.439331, -99.119613, "Línea 4 · B"),
                Estacion("San Lázaro", 19.431963, -99.113779, "Línea 1 · B"),
                Estacion("Ricardo Flores Magón", 19.436604, -99.103715, "Línea B"),
                Estacion("Romero Rubio", 19.440694, -99.094622, "Línea B"),
                Estacion("Oceanía", 19.4465, -99.0875, "Línea 5 · B"),
                Estacion("Deportivo Oceanía", 19.451094, -99.079385, "Línea B"),
                Estacion("Bosque de Aragón", 19.458151, -99.069324, "Línea B"),
                Estacion("Villa de Aragón", 19.461676, -99.061433, "Línea B"),
                Estacion("Nezahualcóyotl", 19.472879, -99.054644, "Línea B"),
                Estacion("Impulsora", 19.48573, -99.048993, "Línea B"),
                Estacion("Río de los Remedios", 19.490612, -99.04685, "Línea B"),
                Estacion("Múzquiz", 19.501447, -99.042081, "Línea B"),
                Estacion("Ecatepec", 19.515119, -99.036072, "Línea B"),
                Estacion("Olímpica", 19.521278, -99.03338, "Línea B"),
                Estacion("Plaza Aragón", 19.528437, -99.030198, "Línea B"),
                Estacion("Ciudad Azteca", 19.534529, -99.027554, "Línea B")
            )
        )
    )
}
