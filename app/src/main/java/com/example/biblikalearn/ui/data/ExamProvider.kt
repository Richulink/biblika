package com.example.biblikalearn.ui.data

object ExamProvider {

    fun getQuestionsForTopicAndLevel(topicId: Int, level: Int): List<ExamQuestion> {
        return when (topicId) {
            // Tema 1: Geografía Bíblica
            1 -> when (level) {
                1 -> listOf(
                    ExamQuestion(
                        level = 1,
                        intro = "La geografía bíblica se desarrolla principalmente en una región llamada el 'Creciente Fértil'. Esta zona con forma de media luna abarcaba Mesopotamia y Egipto, donde los ríos Tigris, Éufrates y Nilo permitieron el surgimiento de grandes civilizaciones. Aunque rodeada de desiertos, esta franja fértil fue clave para el desarrollo de las primeras historias del Génesis y el contacto con Israel.",
                        question = "¿Cuál de los siguientes ríos NO delimita el Creciente Fértil?",
                        options = listOf("Nilo", "Tigris", "Jordán", "Éufrates"),
                        correctAnswer = "Jordán",
                        conclusion = "El Jordán pertenece a Canaán, pero no forma parte de los sistemas fluviales que definen el Creciente Fértil."
                    ),
                    ExamQuestion(
                        level = 1,
                        intro = "Jerusalén fue una ciudad estratégica en la historia bíblica. Ubicada en una colina, se convirtió en el centro político y espiritual del pueblo de Israel. Su importancia creció cuando el rey David la conquistó y decidió trasladar allí el Arca de la Alianza, consolidando su papel como capital y lugar sagrado.",
                        question = "¿Qué rey trasladó el Arca de la Alianza a Jerusalén?",
                        options = listOf("Saúl", "David", "Salomón", "Josías"),
                        correctAnswer = "David",
                        conclusion = "David convirtió Jerusalén en capital y centro religioso, preparando el camino para el templo de Salomón."
                    ),
                    ExamQuestion(
                        level = 1,
                        intro = "Egipto aparece en múltiples relatos bíblicos como tierra de refugio y opresión. Fue el lugar donde José prosperó y salvó a su familia del hambre, pero también donde los israelitas fueron esclavizados durante siglos. La liberación de este pueblo bajo el liderazgo de Moisés marcó uno de los eventos más trascendentes: el Éxodo.",
                        question = "¿Quién condujo al pueblo de Israel fuera de Egipto?",
                        options = listOf("Abraham", "Moisés", "Josué", "Isaías"),
                        correctAnswer = "Moisés",
                        conclusion = "Moisés guió el Éxodo, liberando al pueblo de la esclavitud y conduciéndolo hacia la tierra prometida."
                    )
                )

                // Nivel 2
                2 -> listOf(
                    ExamQuestion(
                        level = 2,
                        intro = "El río Jordán fue escenario de varios acontecimientos bíblicos importantes, incluyendo el cruce de los israelitas hacia la tierra prometida y el bautismo de Jesús.",
                        question = "¿Quién bautizó a Jesús en el río Jordán?",
                        options = listOf("Pedro", "Juan el Bautista", "Moisés", "Elías"),
                        correctAnswer = "Juan el Bautista",
                        conclusion = "Juan el Bautista bautizó a Jesús en el Jordán, marcando el inicio de su ministerio público."
                    ),
                    ExamQuestion(
                        level = 2,
                        intro = "La ciudad de Jericó es conocida por ser la primera ciudad conquistada por los israelitas al entrar en Canaán.",
                        question = "¿Quién lideró la conquista de Jericó?",
                        options = listOf("Josué", "David", "Samuel", "Saúl"),
                        correctAnswer = "Josué",
                        conclusion = "Josué lideró la conquista de Jericó, siguiendo las instrucciones de Dios de rodear la ciudad durante siete días."
                    ),
                    ExamQuestion(
                        level = 2,
                        intro = "El monte Carmelo fue escenario del enfrentamiento entre el profeta Elías y los profetas de Baal.",
                        question = "¿Qué profeta desafió a los profetas de Baal en el monte Carmelo?",
                        options = listOf("Isaías", "Jeremías", "Elías", "Ezequiel"),
                        correctAnswer = "Elías",
                        conclusion = "Elías demostró el poder de Dios en el monte Carmelo, derrotando a los profetas de Baal."
                    )
                )

// Nivel 3
                3 -> listOf(
                    ExamQuestion(
                        level = 3,
                        intro = "El monte Sinaí fue el lugar donde Dios entregó a Moisés las tablas de la Ley, un momento clave en la historia del pueblo de Israel.",
                        question = "¿En qué monte recibió Moisés los Diez Mandamientos?",
                        options = listOf("Monte Carmelo", "Monte Sinaí", "Monte Sion", "Monte Hermón"),
                        correctAnswer = "Monte Sinaí",
                        conclusion = "Moisés recibió los Diez Mandamientos en el monte Sinaí, estableciendo la base de la Ley para Israel."
                    ),
                    ExamQuestion(
                        level = 3,
                        intro = "La ciudad de Betel aparece en varios relatos bíblicos como un lugar de encuentro con Dios.",
                        question = "¿Quién tuvo un sueño en Betel donde veía una escalera que llegaba al cielo?",
                        options = listOf("Jacob", "Isaac", "Abraham", "José"),
                        correctAnswer = "Jacob",
                        conclusion = "Jacob soñó en Betel con una escalera que llegaba al cielo, confirmando la promesa de Dios."
                    ),
                    ExamQuestion(
                        level = 3,
                        intro = "El mar Rojo fue el escenario del milagro en el que los israelitas cruzaron en seco mientras huían de Egipto.",
                        question = "¿Qué mar cruzaron los israelitas al salir de Egipto?",
                        options = listOf("Mar Rojo", "Mar Mediterráneo", "Mar Muerto", "Mar de Galilea"),
                        correctAnswer = "Mar Rojo",
                        conclusion = "Los israelitas cruzaron el mar Rojo gracias al poder de Dios, que abrió las aguas para ellos."
                    )
                )

// Nivel 4
                4 -> listOf(
                    ExamQuestion(
                        level = 4,
                        intro = "El monte Sion se convirtió en símbolo de la presencia de Dios y del lugar donde se estableció Jerusalén como ciudad santa.",
                        question = "¿Qué monte está asociado con Jerusalén y la presencia de Dios?",
                        options = listOf("Monte Sinaí", "Monte Carmelo", "Monte Sion", "Monte Hermón"),
                        correctAnswer = "Monte Sion",
                        conclusion = "El monte Sion se asocia con Jerusalén y la presencia de Dios, siendo símbolo de su pueblo."
                    ),
                    ExamQuestion(
                        level = 4,
                        intro = "El mar de Galilea fue escenario de varios milagros de Jesús, incluyendo caminar sobre el agua y calmar la tormenta.",
                        question = "¿En qué mar Jesús caminó sobre el agua?",
                        options = listOf("Mar Rojo", "Mar de Galilea", "Mar Muerto", "Mar Mediterráneo"),
                        correctAnswer = "Mar de Galilea",
                        conclusion = "Jesús caminó sobre el mar de Galilea, mostrando su poder sobre la naturaleza."
                    ),
                    ExamQuestion(
                        level = 4,
                        intro = "La ciudad de Nazaret fue el lugar donde Jesús creció y vivió gran parte de su infancia.",
                        question = "¿En qué ciudad creció Jesús?",
                        options = listOf("Belén", "Jerusalén", "Nazaret", "Capernaúm"),
                        correctAnswer = "Nazaret",
                        conclusion = "Jesús creció en Nazaret, cumpliendo la profecía de que sería llamado nazareno."
                    )
                )

                else -> emptyList()
            }

            // Tema 2: Historia Bíblica
            2 -> when (level) {
                1 -> listOf(
                    ExamQuestion(
                        level = 1,
                        intro = "Jonás fue un profeta que recibió la misión de predicar en Nínive...",
                        question = "¿Quién fue tragado por un gran pez?",
                        options = listOf("Jonás", "Pedro", "Pablo", "Elías"),
                        correctAnswer = "Jonás",
                        conclusion = "Jonás vivió esta experiencia como lección de obediencia..."
                    ),
                    ExamQuestion(
                        level = 1,
                        intro = "En las bodas de Caná, narradas en el Evangelio de Juan...",
                        question = "¿Cuál fue el primer milagro de Jesús?",
                        options = listOf("Sanar a un ciego", "Caminar sobre el agua", "Convertir el agua en vino", "Multiplicar los panes"),
                        correctAnswer = "Convertir el agua en vino",
                        conclusion = "El milagro de Caná fortaleció la fe de sus discípulos..."
                    ),
                    ExamQuestion(
                        level = 1,
                        intro = "David, un joven pastor, se enfrentó al gigante filisteo Goliat...",
                        question = "¿Qué joven derrotó al gigante Goliat?",
                        options = listOf("Saúl", "David", "Samuel", "Josué"),
                        correctAnswer = "David",
                        conclusion = "David venció a Goliat con una honda..."
                    )
                )
                // Nivel 2
                2 -> listOf(
                    ExamQuestion(
                        level = 2,
                        intro = "El rey Salomón fue conocido por su sabiduría y por construir el primer templo en Jerusalén, consolidando la ciudad como centro espiritual.",
                        question = "¿Qué rey construyó el primer templo en Jerusalén?",
                        options = listOf("David", "Salomón", "Josías", "Ezequías"),
                        correctAnswer = "Salomón",
                        conclusion = "Salomón construyó el templo, consolidando Jerusalén como centro espiritual de Israel."
                    ),
                    ExamQuestion(
                        level = 2,
                        intro = "El profeta Samuel ungió a Saúl como el primer rey de Israel, marcando el inicio de la monarquía.",
                        question = "¿Quién fue el primer rey de Israel?",
                        options = listOf("David", "Saúl", "Salomón", "Josué"),
                        correctAnswer = "Saúl",
                        conclusion = "Saúl fue el primer rey de Israel, elegido por Dios a través del profeta Samuel."
                    ),
                    ExamQuestion(
                        level = 2,
                        intro = "El exilio en Babilonia fue un período de gran sufrimiento para el pueblo de Israel tras la destrucción de Jerusalén.",
                        question = "¿Qué imperio llevó a los israelitas al exilio?",
                        options = listOf("Egipcio", "Babilónico", "Asirio", "Persa"),
                        correctAnswer = "Babilónico",
                        conclusion = "El imperio babilónico llevó a los israelitas al exilio tras la destrucción de Jerusalén."
                    )
                )

// Nivel 3
                3 -> listOf(
                    ExamQuestion(
                        level = 3,
                        intro = "El rey Josías fue recordado por sus reformas religiosas y por redescubrir el libro de la Ley en el templo.",
                        question = "¿Qué rey impulsó reformas religiosas tras hallar el libro de la Ley?",
                        options = listOf("Josías", "David", "Salomón", "Saúl"),
                        correctAnswer = "Josías",
                        conclusion = "Josías impulsó reformas religiosas, devolviendo al pueblo la obediencia a la Ley de Dios."
                    ),
                    ExamQuestion(
                        level = 3,
                        intro = "El profeta Elías fue llevado al cielo en un carro de fuego, un evento único en la historia bíblica.",
                        question = "¿Qué profeta fue llevado al cielo en un carro de fuego?",
                        options = listOf("Isaías", "Elías", "Jeremías", "Ezequiel"),
                        correctAnswer = "Elías",
                        conclusion = "Elías fue llevado al cielo en un carro de fuego, mostrando su relación especial con Dios."
                    ),
                    ExamQuestion(
                        level = 3,
                        intro = "El libro de Ester relata cómo una joven judía se convirtió en reina de Persia y salvó a su pueblo.",
                        question = "¿Quién fue la reina judía que salvó a su pueblo en Persia?",
                        options = listOf("Rut", "Ester", "Débora", "Abigaíl"),
                        correctAnswer = "Ester",
                        conclusion = "Ester intercedió ante el rey de Persia y salvó a su pueblo de la destrucción."
                    )
                )

// Nivel 4
                4 -> listOf(
                    ExamQuestion(
                        level = 4,
                        intro = "El profeta Daniel fue conocido por su fidelidad a Dios y por sobrevivir en el foso de los leones.",
                        question = "¿Qué profeta sobrevivió en el foso de los leones?",
                        options = listOf("Daniel", "Jeremías", "Isaías", "Ezequiel"),
                        correctAnswer = "Daniel",
                        conclusion = "Daniel sobrevivió en el foso de los leones gracias a la protección de Dios."
                    ),
                    ExamQuestion(
                        level = 4,
                        intro = "El rey Nabucodonosor tuvo un sueño que solo Daniel pudo interpretar, revelando el futuro de los reinos.",
                        question = "¿Quién interpretó los sueños del rey Nabucodonosor?",
                        options = listOf("José", "Daniel", "Samuel", "Elías"),
                        correctAnswer = "Daniel",
                        conclusion = "Daniel interpretó los sueños de Nabucodonosor, mostrando la soberanía de Dios sobre los reinos."
                    ),
                    ExamQuestion(
                        level = 4,
                        intro = "El libro de Nehemías relata la reconstrucción de los muros de Jerusalén tras el exilio.",
                        question = "¿Quién lideró la reconstrucción de los muros de Jerusalén?",
                        options = listOf("Esdras", "Nehemías", "Zorobabel", "Josías"),
                        correctAnswer = "Nehemías",
                        conclusion = "Nehemías lideró la reconstrucción de los muros de Jerusalén, restaurando la seguridad de la ciudad."
                    )
                )

                else -> emptyList()
            }

            // Tema 3: Tanakh
            3 -> when (level) {
                1 -> listOf(
                    ExamQuestion(
                        level = 1,
                        intro = "En el monte Sinaí, tras la salida de Egipto, Dios entregó a Moisés las tablas de la Ley. Los Diez Mandamientos se convirtieron en el fundamento moral y espiritual del pueblo de Israel, marcando la relación entre Dios y su pueblo.",
                        question = "¿Quién recibió los Diez Mandamientos?",
                        options = listOf("Abraham", "Moisés", "Josué", "Isaías"),
                        correctAnswer = "Moisés",
                        conclusion = "Moisés recibió la Ley en el monte Sinaí, estableciendo las bases de la vida religiosa y ética de Israel."
                    ),
                    ExamQuestion(
                        level = 1,
                        intro = "El Apocalipsis, escrito por Juan, es el último libro del Nuevo Testamento. Contiene visiones proféticas sobre el fin de los tiempos, la lucha entre el bien y el mal, y la esperanza de la victoria final de Dios.",
                        question = "¿Cuál es el último libro de la Biblia?",
                        options = listOf("Apocalipsis", "Hechos", "Romanos", "Éxodo"),
                        correctAnswer = "Apocalipsis",
                        conclusion = "El Apocalipsis cierra la Biblia con mensajes de juicio y esperanza, mostrando la victoria definitiva de Dios."
                    ),
                    ExamQuestion(
                        level = 1,
                        intro = "El profeta Isaías es uno de los más influyentes del Antiguo Testamento. Entre sus mensajes destaca la figura del 'siervo sufriente', que anticipa la obra redentora del Mesías y su sacrificio por la humanidad.",
                        question = "¿Qué profeta habló de un 'siervo sufriente'?",
                        options = listOf("Jeremías", "Isaías", "Ezequiel", "Daniel"),
                        correctAnswer = "Isaías",
                        conclusion = "Isaías describió al siervo sufriente, anticipando la obra de Cristo como redentor de la humanidad."
                    )
                )

                // Nivel 2
                2 -> listOf(
                    ExamQuestion(
                        level = 2,
                        intro = "El profeta Jeremías anunció la destrucción de Jerusalén y el exilio en Babilonia, llamando al pueblo al arrepentimiento.",
                        question = "¿Qué profeta anunció la destrucción de Jerusalén y el exilio?",
                        options = listOf("Isaías", "Jeremías", "Ezequiel", "Daniel"),
                        correctAnswer = "Jeremías",
                        conclusion = "Jeremías profetizó la caída de Jerusalén y el exilio en Babilonia como consecuencia de la desobediencia del pueblo."
                    ),
                    ExamQuestion(
                        level = 2,
                        intro = "El libro de Rut narra la historia de una mujer moabita que mostró fidelidad a su suegra Noemí y se convirtió en antepasada de David.",
                        question = "¿Quién fue la mujer moabita que se convirtió en antepasada del rey David?",
                        options = listOf("Rut", "Ester", "Débora", "Abigaíl"),
                        correctAnswer = "Rut",
                        conclusion = "Rut mostró fidelidad a Noemí y se convirtió en antepasada del rey David."
                    ),
                    ExamQuestion(
                        level = 2,
                        intro = "El profeta Ezequiel tuvo visiones sobre la gloria de Dios y la restauración de Israel durante el exilio en Babilonia.",
                        question = "¿Qué profeta tuvo visiones sobre la gloria de Dios junto al río Quebar?",
                        options = listOf("Isaías", "Jeremías", "Ezequiel", "Daniel"),
                        correctAnswer = "Ezequiel",
                        conclusion = "Ezequiel tuvo visiones de la gloria de Dios y anunció la futura restauración de Israel."
                    )
                )

// Nivel 3
                3 -> listOf(
                    ExamQuestion(
                        level = 3,
                        intro = "El libro de Daniel relata cómo este profeta permaneció fiel a Dios en medio de la corte babilónica.",
                        question = "¿Qué jóvenes fueron arrojados al horno de fuego por no adorar la estatua del rey?",
                        options = listOf("Sadrac, Mesac y Abednego", "Pedro, Juan y Santiago", "José, Rubén y Simeón", "Elías, Eliseo y Samuel"),
                        correctAnswer = "Sadrac, Mesac y Abednego",
                        conclusion = "Sadrac, Mesac y Abednego fueron librados del horno de fuego por la intervención divina."
                    ),
                    ExamQuestion(
                        level = 3,
                        intro = "El libro de Job presenta la historia de un hombre justo que sufrió grandes pruebas pero mantuvo su fe en Dios.",
                        question = "¿Quién dijo: 'El Señor dio, el Señor quitó; bendito sea el nombre del Señor'?",
                        options = listOf("Moisés", "David", "Job", "Isaías"),
                        correctAnswer = "Job",
                        conclusion = "Job pronunció estas palabras mostrando su fe y confianza en Dios a pesar de sus sufrimientos."
                    ),
                    ExamQuestion(
                        level = 3,
                        intro = "El libro de Proverbios contiene enseñanzas de sabiduría atribuidas principalmente al rey Salomón.",
                        question = "¿Quién es considerado el principal autor de los Proverbios?",
                        options = listOf("David", "Salomón", "Isaías", "Samuel"),
                        correctAnswer = "Salomón",
                        conclusion = "El rey Salomón es considerado el principal autor de los Proverbios, que transmiten sabiduría práctica para la vida."
                    )
                )

// Nivel 4
                4 -> listOf(
                    ExamQuestion(
                        level = 4,
                        intro = "El libro de Lamentaciones expresa el dolor del pueblo tras la destrucción de Jerusalén.",
                        question = "¿Qué libro bíblico contiene poemas de dolor por la destrucción de Jerusalén?",
                        options = listOf("Lamentaciones", "Proverbios", "Eclesiastés", "Cantares"),
                        correctAnswer = "Lamentaciones",
                        conclusion = "El libro de Lamentaciones refleja el sufrimiento del pueblo tras la caída de Jerusalén."
                    ),
                    ExamQuestion(
                        level = 4,
                        intro = "El libro de Eclesiastés reflexiona sobre el sentido de la vida y la vanidad de las cosas terrenales.",
                        question = "¿Qué frase se repite en Eclesiastés para describir la vida?",
                        options = listOf("Todo es amor", "Todo es vanidad", "Todo es justicia", "Todo es sabiduría"),
                        correctAnswer = "Todo es vanidad",
                        conclusion = "Eclesiastés repite la frase 'Todo es vanidad' para mostrar la fugacidad de las cosas terrenales."
                    ),
                    ExamQuestion(
                        level = 4,
                        intro = "El Cantar de los Cantares es un poema que celebra el amor entre un hombre y una mujer.",
                        question = "¿Qué libro bíblico celebra el amor humano en forma de poesía?",
                        options = listOf("Salmos", "Cantar de los Cantares", "Proverbios", "Eclesiastés"),
                        correctAnswer = "Cantar de los Cantares",
                        conclusion = "El Cantar de los Cantares celebra el amor humano como reflejo del amor divino."
                    )
                )

                else -> emptyList()
            }

            else -> emptyList()
        }
    }
}

