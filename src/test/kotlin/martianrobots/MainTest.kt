package martianrobots

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MainTest {
    private fun resource(name: String): String =
        checkNotNull(javaClass.getResource("/$name")) { "missing test resource $name" }.readText()

    @Test
    fun `should print the sample output for the sample input`() {
        // GIVEN
        val out = StringBuilder()
        val err = StringBuilder()

        // WHEN
        val exitCode = runCli(resource("sample-input.txt"), out, err)

        // THEN
        assertEquals(0, exitCode)
        assertEquals(resource("sample-output.txt").lines(), out.toString().lines())
        assertEquals("", err.toString())
    }

    @Test
    fun `should report invalid input on stderr with exit code 1 and no partial output`() {
        // GIVEN the first robot is valid, the second has an unknown instruction
        val input = "5 3\n1 1 E\nF\n2 2 N\nFQ\n"
        val out = StringBuilder()
        val err = StringBuilder()

        // WHEN
        val exitCode = runCli(input, out, err)

        // THEN
        assertEquals(1, exitCode)
        assertEquals("", out.toString())
        assertTrue(err.startsWith("Invalid input: line 5: unknown instruction 'Q'"), err.toString())
    }
}
