package com.example.phonelocator.utils

/**
 * Утилиты для форматирования и валидации номеров телефонов.
 * Поддержка кодов операторов Российской Федерации.
 */
object PhoneFormatter {

    data class OperatorInfo(
        val name: String,
        val fullName: String,
        val code: String
    )

    private val RUSSIAN_OPERATORS = mapOf(
        // МТС
        "910" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "911" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "912" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "913" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "914" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "915" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "916" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "917" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "918" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "919" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "930" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "931" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "932" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "933" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "934" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "936" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "937" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "938" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "950" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "951" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "952" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "953" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "956" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "960" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "961" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "962" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "963" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "964" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "965" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "966" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "968" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "969" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "980" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "981" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "982" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "984" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "985" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "988" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "989" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        // Билайн
        "910" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "920" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "921" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "922" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "926" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "929" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "930" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "950" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "960" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "961" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "962" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "963" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "964" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "965" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "966" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "968" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "969" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "980" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "981" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "982" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "984" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "985" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "988" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "989" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        // Мегафон
        "920" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "921" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "922" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "926" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "929" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "930" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "950" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "960" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "961" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "962" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "963" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "964" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "965" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "966" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "968" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "969" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "980" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "981" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "982" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "984" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "985" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "988" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "989" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        // Yota
        "940" to OperatorInfo("Yota", "Yota", "YOTA"),
        "990" to OperatorInfo("Yota", "Yota", "YOTA"),
        // Tele2
        "920" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "921" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "922" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "926" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "929" to OperatorInfo("Билайн", "VimpelCom", "BEELINE"),
        "930" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "950" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "960" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "961" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "962" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "963" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "964" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "965" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "966" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "968" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "969" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "980" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "981" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "982" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "984" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "985" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "988" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        "989" to OperatorInfo("МТС", "Mobile TeleSystems", "MTS"),
        // Тинькофф Мобайл
        "990" to OperatorInfo("Yota", "Yota", "YOTA"),
        "991" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "992" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "993" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "994" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "995" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "996" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "997" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "998" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF"),
        "999" to OperatorInfo("Тинькофф Мобайл", "Tinkoff Mobile", "TINKOFF")
    )

    /**
     * Форматирование номера телефона в международный формат
     */
    fun formatPhoneNumber(input: String): String {
        val digits = input.filter { it.isDigit() }
        return when {
            digits.startsWith("8") && digits.length == 11 -> "+7${digits.substring(1)}"
            digits.startsWith("7") && digits.length == 11 -> "+$digits"
            digits.length == 10 -> "+7$digits"
            else -> input
        }
    }

    /**
     * Проверка валидности российского номера
     */
    fun isValidRussianNumber(input: String): Boolean {
        val digits = input.filter { it.isDigit() }
        return when {
            digits.startsWith("8") && digits.length == 11 -> {
                val code = digits.substring(1, 4)
                RUSSIAN_OPERATORS.containsKey(code)
            }
            digits.startsWith("7") && digits.length == 11 -> {
                val code = digits.substring(1, 4)
                RUSSIAN_OPERATORS.containsKey(code)
            }
            digits.length == 10 -> {
                val code = digits.substring(0, 3)
                RUSSIAN_OPERATORS.containsKey(code)
            }
            else -> false
        }
    }

    /**
     * Получить оператора по номеру
     */
    fun getOperator(input: String): OperatorInfo? {
        val digits = input.filter { it.isDigit() }
        val code = when {
            digits.startsWith("8") && digits.length == 11 -> digits.substring(1, 4)
            digits.startsWith("7") && digits.length == 11 -> digits.substring(1, 4)
            digits.length == 10 -> digits.substring(0, 3)
            else -> return null
        }
        return RUSSIAN_OPERATORS[code]
    }
}