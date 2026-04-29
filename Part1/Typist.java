/**
 * Write a description of class Typist here.
 *
 * Starter code generously abandoned by Ty Posaurus, your predecessor,
 * who typed with two fingers and considered that "good enough".
 * He left a sticky note: "the slide-back thing is optional probably".
 * It is not optional. Good luck.
 *
 * @author Aayan Saad
 * @version 4:00am 28/4/2006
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
        setAccuracy(typistAccuracy);
        progress = 0;
        burntOut = false;
        burnoutTurnsRemaining = 0;
    }

    public void burnOut(int turns)
    {
        burntOut = true;
        burnoutTurnsRemaining = turns;
    }

    public void recoverFromBurnout()
    {
        if (burntOut)
        {
            burnoutTurnsRemaining--;
            if (burnoutTurnsRemaining <= 0)
            {
                burntOut = false;
                burnoutTurnsRemaining = 0;
            }
        }
    }

    public boolean isBurntOut()
    {
        return burntOut;
    }

    public int getBurnoutTurnsRemaining()
    {
        return burnoutTurnsRemaining;
    }

    public void typeCharacter()
    {
        progress++;
    }

    public void slideBack(int amount)
    {
        progress = progress - amount;
        if (progress < 0)
        {
            progress = 0;
        }
    }

    public int getProgress()
    {
        return progress;
    }

    public double getAccuracy() 
    {
        return accuracy;
    }

    public String getName() 
    {
        return name;
    }

    public char getSymbol() 
    {
        return symbol;
    }
    
    public void resetToStart() 
    {
        progress = 0;
        burntOut = false;
        burnoutTurnsRemaining = 0;
    }
    
    public void setAccuracy(double newAccuracy)
    {
        if (newAccuracy < 0.0)
        {
            accuracy = 0.0;
        }
        else if (newAccuracy > 1.0)
        {
            accuracy = 1.0;
        }
        else
        {
            accuracy = newAccuracy;
        }
    }

    public void setSymbol(char newSymbol) 
    {
        symbol = newSymbol;
    }
}