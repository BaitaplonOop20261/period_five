package com.room304.dialogue;

/**
 * A displayed option and a line reference, never executable story conditions. A locked option stays visible
 * but cannot be selected or chosen; Java story code decides when to lock it.
 */
public final class DialogueChoice {
    private String id;
    private String text;
    private String next;
    private boolean locked;

    public DialogueChoice() {}
    public DialogueChoice(String id, String text, String next) { this(id, text, next, false); }
    public DialogueChoice(String id, String text, String next, boolean locked) {
        this.id = id; this.text = text; this.next = next; this.locked = locked;
    }

    public String getId() { return id; }
    public String getText() { return text; }
    public String getNext() { return next; }
    public boolean isLocked() { return locked; }
}
