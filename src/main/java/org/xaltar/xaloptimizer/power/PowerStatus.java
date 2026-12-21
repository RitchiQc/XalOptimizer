package org.xaltar.xaloptimizer.power;

//? if >=26.1 {
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

/** Reads the Windows power status (on battery) through the Foreign Function & Memory API. */
public final class PowerStatus {
    private static final int ACLINE_STATUS_OFFLINE = 0;
    private static final StructLayout POWER_STATUS_LAYOUT = MemoryLayout.structLayout(
            ValueLayout.JAVA_BYTE.withName("ACLineStatus"),
            ValueLayout.JAVA_BYTE.withName("BatteryFlag"),
            ValueLayout.JAVA_BYTE.withName("BatteryLifePercent"),
            ValueLayout.JAVA_BYTE.withName("SystemStatusFlag"),
            ValueLayout.JAVA_INT.withName("BatteryLifeTime"),
            ValueLayout.JAVA_INT.withName("BatteryFullLifeTime"));
    private static final MethodHandle GET_SYSTEM_POWER_STATUS = createHandle();

    private PowerStatus() {
    }

    private static MethodHandle createHandle() {
        try {
            Linker linker = Linker.nativeLinker();
            MemorySegment address = linker.defaultLookup().find("GetSystemPowerStatus").orElse(null);
            if (address == null) {
                return null;
            }
            return linker.downcallHandle(
                    address, FunctionDescriptor.of(ValueLayout.JAVA_INT, POWER_STATUS_LAYOUT));
        } catch (RuntimeException error) {
            return null;
        }
    }

    /** Returns true when the machine is running on battery power. */
    public static boolean isOnBattery() {
        MethodHandle handle = GET_SYSTEM_POWER_STATUS;
        if (handle == null) {
            return false;
        }
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment status = arena.allocate(POWER_STATUS_LAYOUT);
            int result = (int) handle.invokeExact(status);
            if (result == 0) {
                return false;
            }
            return status.get(ValueLayout.JAVA_BYTE, 0L) == ACLINE_STATUS_OFFLINE;
        } catch (Throwable error) {
            return false;
        }
    }
}
//?} else {
/*/^* Stub used on Java 21 targets where the FFM API is not available. ^/
public final class PowerStatus {
    private PowerStatus() {
    }

    public static boolean isOnBattery() {
        return false;
    }
}
*///?}
