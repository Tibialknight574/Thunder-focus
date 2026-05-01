package com.zenitsu.focus;

/**
 * BreathingForm defines the behavior for different focus modes.
 * Demonstrates Polymorphism.
 */
public interface BreathingForm {
    String getFormName();
    int getFocusDuration();
    String getVfxStyle();

    // Default implementation for First Form
    class FirstForm implements BreathingForm {
        @Override public String getFormName() { return "First Form: Thunderclap and Flash"; }
        @Override public int getFocusDuration() { return 1500; } // 25 mins
        @Override public String getVfxStyle() { return "lightning-glow"; }
    }

    // Godspeed variation
    class Godspeed implements BreathingForm {
        @Override public String getFormName() { return "First Form: Godspeed"; }
        @Override public int getFocusDuration() { return 300; } // 5 mins intensive
        @Override public String getVfxStyle() { return "lightning-intense"; }
    }
}
