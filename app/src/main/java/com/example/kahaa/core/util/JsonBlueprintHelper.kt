package com.example.kahaa.core.util

import com.example.kahaa.core.result.AppResult
import com.example.kahaa.domain.model.AnswerKey
import com.example.kahaa.domain.model.BlueprintQuestionInput
import com.example.kahaa.domain.model.ParsedQuestionBlueprint
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Helper milik Person 3 (Admin Panel) untuk membuat template blueprint JSON
 * serta memvalidasi & mem-parsing file JSON upload bank soal secara menyeluruh.
 */
object JsonBlueprintHelper {

    fun generateTemplateJson(): String {
        val root = JsonObject().apply {
            addProperty("bankName", "Contoh Bank Soal")
            addProperty("description", "Template blueprint JSON soal KaHaa (UTF-8).")
            add("questions", JsonArray().apply {
                add(JsonObject().apply {
                    addProperty("category", "Pengetahuan Umum")
                    addProperty("question", "Apa ibu kota negara Indonesia saat ini?")
                    add("options", JsonArray().apply {
                        add("Jakarta")
                        add("Bandung")
                        add("Surabaya")
                        add("Medan")
                    })
                    addProperty("correctAnswer", "A")
                })
                add(JsonObject().apply {
                    addProperty("category", "Sejarah")
                    addProperty("question", "Pada tahun berapakah Proklamasi Kemerdekaan Indonesia dibacakan?")
                    add("options", JsonArray().apply {
                        add("1942")
                        add("1945")
                        add("1949")
                        add("1950")
                    })
                    addProperty("correctAnswer", "B")
                })
            })
        }
        return GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root)
    }

    fun parseAndValidateBlueprint(jsonString: String): AppResult<ParsedQuestionBlueprint> {
        if (jsonString.isBlank()) {
            return AppResult.Error("File JSON kosong.")
        }
        val cleanJson = jsonString.removePrefix("\uFEFF").trim()
        val rootElement: JsonElement = try {
            JsonParser.parseString(cleanJson)
        } catch (e: Exception) {
            return AppResult.Error("Format JSON tidak valid: ${e.message ?: "kesalahan sintaks"}", cause = e)
        }

        if (!rootElement.isJsonObject) {
            return AppResult.Error("Struktur root JSON harus berupa object { ... }.")
        }
        val root = rootElement.asJsonObject
        val bankName = root.getStringOrNull("bankName") ?: root.getStringOrNull("bank_name")
        val description = root.getStringOrNull("description")

        val questionsElement = root.get("questions")
            ?: return AppResult.Error("Field 'questions' wajib ada dan berupa array soal.")
        if (!questionsElement.isJsonArray) {
            return AppResult.Error("Field 'questions' harus berupa array [ ... ].")
        }

        val questionsArray = questionsElement.asJsonArray
        if (questionsArray.size() == 0) {
            return AppResult.Error("Daftar 'questions' tidak boleh kosong.")
        }

        val errors = mutableListOf<String>()
        val parsedQuestions = mutableListOf<BlueprintQuestionInput>()

        questionsArray.forEachIndexed { idx, element ->
            val itemNumber = idx + 1
            if (!element.isJsonObject) {
                errors.add("Soal #$itemNumber: Format item harus berupa JSON object.")
                return@forEachIndexed
            }
            val obj = element.asJsonObject
            val category = (obj.getStringOrNull("category") ?: "").trim()
            val questionText = (obj.getStringOrNull("question") ?: "").trim()
            val options = extractOptions(obj)
            val answerKey = extractAnswerKey(obj, options)

            if (category.isEmpty()) {
                errors.add("Soal #$itemNumber: Kategori tidak boleh kosong.")
            }
            if (questionText.isEmpty()) {
                errors.add("Soal #$itemNumber: Pertanyaan tidak boleh kosong.")
            }
            if (options.size != 4 || options.any { it.isBlank() }) {
                errors.add("Soal #$itemNumber: Harus memiliki tepat 4 pilihan jawaban (A, B, C, D) yang tidak kosong.")
            }
            if (answerKey == null) {
                errors.add("Soal #$itemNumber: Jawaban benar harus bernilai A, B, C, atau D.")
            }

            if (category.isNotEmpty() && questionText.isNotEmpty() && options.size == 4 && options.none { it.isBlank() } && answerKey != null) {
                parsedQuestions.add(
                    BlueprintQuestionInput(
                        category = category,
                        question = questionText,
                        optionA = options[0].trim(),
                        optionB = options[1].trim(),
                        optionC = options[2].trim(),
                        optionD = options[3].trim(),
                        correctAnswer = answerKey
                    )
                )
            }
        }

        if (errors.isNotEmpty()) {
            val previewErrors = errors.take(5).joinToString("\n")
            val suffix = if (errors.size > 5) "\n...dan ${errors.size - 5} kesalahan lainnya." else ""
            return AppResult.Error("Validasi JSON gagal:\n$previewErrors$suffix")
        }

        return AppResult.Success(
            ParsedQuestionBlueprint(
                bankName = bankName?.trim()?.takeIf { it.isNotEmpty() },
                description = description?.trim(),
                questions = parsedQuestions
            )
        )
    }

    private fun extractOptions(obj: JsonObject): List<String> {
        val optionsElem = obj.get("options")
        if (optionsElem != null && optionsElem.isJsonArray) {
            return optionsElem.asJsonArray.mapNotNull { item ->
                if (item.isJsonPrimitive) item.asString else null
            }
        }
        val optA = obj.getStringOrNull("option_a") ?: obj.getStringOrNull("optionA")
        val optB = obj.getStringOrNull("option_b") ?: obj.getStringOrNull("optionB")
        val optC = obj.getStringOrNull("option_c") ?: obj.getStringOrNull("optionC")
        val optD = obj.getStringOrNull("option_d") ?: obj.getStringOrNull("optionD")
        return listOfNotNull(optA, optB, optC, optD)
    }

    private fun extractAnswerKey(obj: JsonObject, options: List<String>): AnswerKey? {
        val rawAnswer = obj.getStringOrNull("correctAnswer") ?: obj.getStringOrNull("correct_answer")
        if (rawAnswer != null) {
            AnswerKey.fromString(rawAnswer)?.let { return it }
            val matchedIndex = options.indexOfFirst { it.trim().equals(rawAnswer.trim(), ignoreCase = true) }
            if (matchedIndex in 0..3) {
                return AnswerKey.fromIndex(matchedIndex)
            }
        }
        val indexElem = obj.get("correctIndex") ?: obj.get("correct_index")
        if (indexElem != null && indexElem.isJsonPrimitive && indexElem.asJsonPrimitive.isNumber) {
            return AnswerKey.fromIndex(indexElem.asInt)
        }
        return null
    }

    private fun JsonObject.getStringOrNull(key: String): String? {
        val elem = get(key) ?: return null
        return if (elem.isJsonPrimitive && elem.asJsonPrimitive.isString) elem.asString else null
    }
}
