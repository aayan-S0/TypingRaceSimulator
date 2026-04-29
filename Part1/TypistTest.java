public class TypistTest
{
    public static void main(String[] args)
    {
        testTypeCharacter();
        testSlideBack();
        testSlideBackCannotGoBelowZero();
        testBurnoutCountdown();
        testResetToStart();
        testAccuracyClamping();
        testConstructorAccuracyClamping();
    }

    // Test 1: normal forward movement
    static void testTypeCharacter()
    {
        Typist t = new Typist('①', "TURBOFINGERS", 0.85);
        t.typeCharacter();
        t.typeCharacter();
        t.typeCharacter();
        System.out.println("Test 1 - typeCharacter: progress = " + t.getProgress() + " (expected 3)");
    }

    // Test 2: slideBack reduces progress
    static void testSlideBack()
    {
        Typist t = new Typist('②', "QWERTY_QUEEN", 0.60);
        t.typeCharacter();
        t.typeCharacter();
        t.typeCharacter();
        t.slideBack(2);
        System.out.println("Test 2 - slideBack: progress = " + t.getProgress() + " (expected 1)");
    }

    // Test 3: progress cannot go below zero
    static void testSlideBackCannotGoBelowZero()
    {
        Typist t = new Typist('③', "HUNT_N_PECK", 0.30);
        t.typeCharacter();
        t.slideBack(5);
        System.out.println("Test 3 - slideBack zero clamp: progress = " + t.getProgress() + " (expected 0)");
    }

    // Test 4: burnout counts down and clears
    static void testBurnoutCountdown()
    {
        Typist t = new Typist('①', "TURBOFINGERS", 0.85);
        t.burnOut(3);
        System.out.println("Test 4a - burnt out: " + t.isBurntOut() + " (expected true)");
        t.recoverFromBurnout();
        System.out.println("Test 4b - turns remaining: " + t.getBurnoutTurnsRemaining() + " (expected 2)");
        t.recoverFromBurnout();
        System.out.println("Test 4b2 - turns remaining: " + t.getBurnoutTurnsRemaining() + " (expected 1)");
        t.recoverFromBurnout();
        System.out.println("Test 4c - burnt out after recovery: " + t.isBurntOut() + " (expected false)");
    }
    // Test 5: resetToStart clears progress and burnout
    static void testResetToStart()
    {
        Typist t = new Typist('②', "QWERTY_QUEEN", 0.60);
        t.typeCharacter();
        t.typeCharacter();
        t.burnOut(3);
        t.resetToStart();
        System.out.println("Test 5a - progress after reset: " + t.getProgress() + " (expected 0)");
        System.out.println("Test 5b - burnt out after reset: " + t.isBurntOut() + " (expected false)");
    }

    // Test 6: accuracy clamping via setAccuracy()
    static void testAccuracyClamping()
    {
        Typist t = new Typist('③', "HUNT_N_PECK", 0.30);
        t.setAccuracy(1.5);
        System.out.println("Test 6a - accuracy clamped above 1: " + t.getAccuracy() + " (expected 1.0)");
        t.setAccuracy(-0.5);
        System.out.println("Test 6b - accuracy clamped below 0: " + t.getAccuracy() + " (expected 0.0)");
    }

    // Test 7: accuracy clamping via constructor
    static void testConstructorAccuracyClamping()
    {
        Typist t = new Typist('①', "TURBOFINGERS", 1.5);
        System.out.println("Test 7 - constructor clamp above 1: " + t.getAccuracy() + " (expected 1.0)");
    }
}