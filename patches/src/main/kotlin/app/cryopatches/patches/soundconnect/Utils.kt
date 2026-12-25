package app.cryopatches.patches.soundconnect

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Removes the first call to add an item to a Java list after [index], so the item created at [index] is not shown.
 */
internal fun MutableMethod.removeNextListAdd(index: Int) {
    val offset = instructions.drop(index + 1).indexOfFirst {
        val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
        reference?.name == "add" && reference.definingClass.startsWith("Ljava/util/")
    }
    check(offset >= 0) { "No list add after index $index in $this" }

    removeInstruction(index + 1 + offset)
}
