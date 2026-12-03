package br.com.semesperanca.frontendleads

import br.com.semesperanca.frontendleads.presentation.activities.normalizeActivityDate
import br.com.semesperanca.frontendleads.presentation.activities.validateActivityForm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ActivityFormConfigTest {
    @Test
    fun `normalizes iso date`() {
        assertEquals("2026-10-15T14:30", normalizeActivityDate("2026-10-15T14:30"))
        assertEquals("2026-10-15T14:30", normalizeActivityDate("2026-10-15 14:30:00"))
    }

    @Test
    fun `normalizes brazilian date`() {
        assertEquals("2026-10-15T14:30", normalizeActivityDate("15/10/2026 14:30"))
    }

    @Test
    fun `rejects invalid dates`() {
        assertNull(normalizeActivityDate(""))
        assertNull(normalizeActivityDate("31/02/2026 10:00"))
        assertNull(normalizeActivityDate("2026-10-15T25:00"))
    }

    @Test
    fun `requires lead and valid date`() {
        val values =
            mapOf(
                "leadId" to "",
                "title" to "Visita",
                "description" to "Descrição",
                "activityDate" to "2026-10-15T14:30",
            )
        assertEquals("Selecione o lead.", validateActivityForm(values))
        assertEquals(
            "Informe a data e hora no formato 2026-10-15T14:30.",
            validateActivityForm(
                values + mapOf("leadId" to "d3f1c2a4-1111-2222-3333-444455556666", "activityDate" to "15-10-2026"),
            ),
        )
        assertNull(
            validateActivityForm(
                values + mapOf("leadId" to "d3f1c2a4-1111-2222-3333-444455556666", "activityDate" to "15/10/2026 14:30"),
            ),
        )
    }
}
