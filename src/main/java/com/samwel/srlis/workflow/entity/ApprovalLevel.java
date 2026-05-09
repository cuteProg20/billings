package com.samwel.srlis.workflow.entity;

public enum ApprovalLevel {
    APPLICATION_APPROVAL_LEVEL_1("Level 1"),
    APPLICATION_APPROVAL_LEVEL_2("Level 2"),
    APPLICATION_APPROVAL_LEVEL_3("Level 3");

    private final String displayName;

    ApprovalLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
