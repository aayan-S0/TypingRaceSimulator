/**
 * Write a description of class Typist here.
 *
 * Starter code generously abandoned by Ty Posaurus, your predecessor,
 * who typed with two fingers and considered that "good enough".
 * He left a sticky note: "the slide-back thing is optional probably".
 * It is not optional. Good luck.
 *
 * @author Aayan Saad
 * @version 12:34pm 27/4/2006
 */
public class Typist
{
    // Fields
    private String name;
    private char symbol;
    private int progress;
    private boolean burntOut;
    private int burnoutTurnsRemaining;
    private double accuracy;

    // Constructor
    public Typist(char typistSymbol, String typistName, double typistAccuracy)
    {
        symbol = typistSymbol;
        name = typistName;
        accuracy = typistAccuracy;
        progress = 0;
        burntOut = true;
        burnoutTurnsRemaining = 0;
    }

    // empty stubs - do not touch yet
    public void burnOut(int turns) {}
    public void recoverFromBurnout() {}
    public double getAccuracy() { return 0.0; }
    public int getProgress() { return 0; }
    public String getName() { return ""; }
    public char getSymbol() { return ' '; }
    public int getBurnoutTurnsRemaining() { return 0; }
    public void resetToStart() {}
    public boolean isBurntOut() { return false; }
    public void typeCharacter() {}
    public void slideBack(int amount) {}
    public void setAccuracy(double newAccuracy) {}
    public void setSymbol(char newSymbol) {}
}