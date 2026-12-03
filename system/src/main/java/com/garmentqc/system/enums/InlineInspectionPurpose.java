
package com.garmentqc.system.enums;

public enum InlineInspectionPurpose {
    INLINE_SEWING("INLINE SEWING"),
    INLINE_FINISHING("INLINE FINISHING");

    private final String label;

    InlineInspectionPurpose(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
