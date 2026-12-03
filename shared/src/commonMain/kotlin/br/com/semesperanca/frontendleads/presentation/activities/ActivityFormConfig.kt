package br.com.semesperanca.frontendleads.presentation.activities

import br.com.semesperanca.frontendleads.data.dto.ActivityDto
import br.com.semesperanca.frontendleads.data.dto.CreateActivityRequestDto
import br.com.semesperanca.frontendleads.data.dto.LeadDto
import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.data.dto.UpdateActivityRequestDto
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldWidth
import br.com.semesperanca.frontendleads.presentation.ui.form.FormOption
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection
import kotlinx.datetime.LocalDate

enum class ActivityCompleted(
    val value: String,
    val label: String,
) {
    PENDING("false", "Pendente"),
    DONE("true", "Concluída"),
}

fun activityFormSections(
    leads: List<LeadDto>,
    properties: List<PropertyDto>,
): List<FormSection> =
    listOf(
        FormSection(
            fields =
                listOf(
                    FormField(
                        key = "leadId",
                        label = "Lead",
                        required = true,
                        type = FormFieldType.DROPDOWN,
                        options = leads.map { FormOption(value = it.id ?: "", label = it.name ?: it.email ?: "Sem nome") },
                    ),
                    FormField(
                        key = "propertyId",
                        label = "Imóvel (opcional)",
                        type = FormFieldType.DROPDOWN,
                        options =
                            listOf(FormOption(value = "", label = "Nenhum")) +
                                properties.map { FormOption(value = it.id, label = it.title) },
                    ),
                    FormField(key = "title", label = "Título", required = true, maxLength = 150),
                    FormField(key = "description", label = "Descrição", required = true, type = FormFieldType.MULTILINE),
                    FormField(
                        key = "activityDate",
                        label = "Data e Hora (yyyy-MM-ddTHH:mm)",
                        required = true,
                        placeholder = "2026-10-15T14:30",
                    ),
                    FormField(
                        key = "completed",
                        label = "Status",
                        type = FormFieldType.DROPDOWN,
                        width = FormFieldWidth.HALF,
                        options = ActivityCompleted.entries.map { FormOption(value = it.value, label = it.label) },
                    ),
                ),
        ),
    )

fun activityFormFields(
    leads: List<LeadDto>,
    properties: List<PropertyDto>,
): List<FormField> = activityFormSections(leads, properties).flatMap { it.fields }

fun activityFormDefaults(activity: ActivityDto? = null): Map<String, String> =
    mapOf(
        "leadId" to (activity?.leadId ?: ""),
        "propertyId" to (activity?.propertyId ?: ""),
        "title" to (activity?.title ?: ""),
        "description" to (activity?.description ?: ""),
        "activityDate" to (activity?.activityDate?.take(16) ?: ""),
        "completed" to (activity?.completed?.toString() ?: "false"),
    )

private val isoActivityDate = Regex("""^(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2})(?::\d{2})?$""")
private val brActivityDate = Regex("""^(\d{2})/(\d{2})/(\d{4})[T ](\d{2}):(\d{2})(?::\d{2})?$""")

fun normalizeActivityDate(raw: String): String? {
    val value = raw.trim()
    isoActivityDate.matchEntire(value)?.let { match ->
        val (year, month, day, hour, minute) = match.destructured
        return toIsoActivityDate(year.toInt(), month.toInt(), day.toInt(), hour.toInt(), minute.toInt())
    }
    brActivityDate.matchEntire(value)?.let { match ->
        val (day, month, year, hour, minute) = match.destructured
        return toIsoActivityDate(year.toInt(), month.toInt(), day.toInt(), hour.toInt(), minute.toInt())
    }
    return null
}

private fun toIsoActivityDate(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
): String? {
    if (hour !in 0..23 || minute !in 0..59) return null
    runCatching { LocalDate(year, month, day) }.getOrElse { return null }
    return buildString {
        append(year.toString().padStart(4, '0'))
        append('-')
        append(month.toString().padStart(2, '0'))
        append('-')
        append(day.toString().padStart(2, '0'))
        append('T')
        append(hour.toString().padStart(2, '0'))
        append(':')
        append(minute.toString().padStart(2, '0'))
    }
}

fun validateActivityForm(values: Map<String, String>): String? {
    val title = values["title"].orEmpty().trim()
    val description = values["description"].orEmpty().trim()
    return when {
        values["leadId"].isNullOrBlank() -> {
            "Selecione o lead."
        }

        title.isBlank() -> {
            "Informe o título."
        }

        title.length > 150 -> {
            "Título deve ter no máximo 150 caracteres."
        }

        description.isBlank() -> {
            "Informe a descrição."
        }

        description.length > 1000 -> {
            "Descrição deve ter no máximo 1000 caracteres."
        }

        normalizeActivityDate(values["activityDate"].orEmpty()) == null -> {
            "Informe a data e hora no formato 2026-10-15T14:30."
        }

        else -> {
            null
        }
    }
}

fun toCreateActivityRequest(values: Map<String, String>): CreateActivityRequestDto {
    fun text(key: String) = values[key]?.trim()?.takeIf { it.isNotEmpty() }
    return CreateActivityRequestDto(
        leadId = text("leadId") ?: "",
        propertyId = text("propertyId"),
        title = text("title") ?: "",
        description = text("description") ?: "",
        activityDate = normalizeActivityDate(values["activityDate"].orEmpty()) ?: "",
    )
}

fun toUpdateActivityRequest(values: Map<String, String>): UpdateActivityRequestDto {
    fun text(key: String) = values[key]?.trim()?.takeIf { it.isNotEmpty() }
    return UpdateActivityRequestDto(
        propertyId = text("propertyId"),
        title = text("title") ?: "",
        description = text("description") ?: "",
        activityDate = normalizeActivityDate(values["activityDate"].orEmpty()) ?: "",
        completed = values["completed"]?.toBooleanStrictOrNull() ?: false,
    )
}
