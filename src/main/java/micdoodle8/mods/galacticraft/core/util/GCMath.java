package micdoodle8.mods.galacticraft.core.util;

import java.util.Random;

public final class GCMath
{
    private GCMath()
    {
    }

    public static int randomInclusive(Random random, int minimum, int maximum)
    {
        return minimum >= maximum ? minimum : minimum + random.nextInt(maximum - minimum + 1);
    }

    public static float sqrt(double value)
    {
        return (float) Math.sqrt(value);
    }
}
