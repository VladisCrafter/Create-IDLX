package com.vladiscrafter.createidlx.util.attachedLabel;

public class AttachedLabelPart {
    public enum PlaceholderType { DOLLAR, BRACKETS, TRIM, TRIM_SHORT, TRIM_ALT, INVALID }

    public enum CaptureGroupValueType { CHARS, FR_DECIMAL, FR_PERCENT, FR_PROPER }
    public enum CaptureGroupOperation { CUT, PRESERVE, NONE }
    public enum CaptureGroupRounding { CEIL, FLOOR, AUTO }

    public static CaptureGroup defaultCG = new CaptureGroup(CaptureGroupValueType.CHARS, 0, CaptureGroupOperation.NONE, CaptureGroupRounding.AUTO);
    public static PlaceholderProperties defaultPr = new PlaceholderProperties(defaultCG, CaptureGroupOperation.NONE, defaultCG);
    public static PlaceholderFlags defaultFl = new PlaceholderFlags(false, false, false);

    public static Placeholder dollar = new Placeholder("$", PlaceholderType.DOLLAR, defaultPr, defaultFl);
    public static Placeholder brackets = new Placeholder("{}", PlaceholderType.BRACKETS, defaultPr, defaultFl);
    public static Placeholder invalid = new Placeholder("", PlaceholderType.INVALID, defaultPr, defaultFl);

    public static non-sealed class Placeholder implements AttachedLabelBreakdownResult {
        private String raw;
        private PlaceholderType type;
        private PlaceholderProperties properties;
        private PlaceholderFlags flags;

        public Placeholder(String raw, PlaceholderType type, PlaceholderProperties properties, PlaceholderFlags flags) {
            this.raw = raw;
            this.type = type;
            this.properties = properties;
            this.flags = flags;
        }

        public Placeholder copy() {
            return new Placeholder(this.raw, this.type, this.properties.copy(), this.flags.copy());
        }

        public String getString() {
            return raw;
        }

        public void setString(String string) {
            raw = string;
        }

        public PlaceholderType type() {
            return type;
        }

        public void setType(PlaceholderType type) {
            this.type = type;
            reconstruct();
        }

        public Placeholder withType(PlaceholderType type) {
            this.type = type;
            return reconstruct();
        }

        public PlaceholderFlags flags() {
            return flags;
        }

        public void setState(PlaceholderFlags flags) {
            this.flags = flags;
            reconstruct();
        }

        public Placeholder withFlags(PlaceholderFlags flags) {
            this.flags = flags;
            return reconstruct();
        }

        public PlaceholderProperties properties() {
            return properties;
        }

        public void setProperties(PlaceholderProperties properties) {
            this.properties = properties;
            reconstruct();
        }

        public Placeholder withProperties(PlaceholderProperties properties) {
            this.properties = properties;
            return reconstruct();
        }

        public int length() {
            return raw.length();
        }

        public boolean isType(PlaceholderType comparable) {
            return type == comparable;
        }

        public boolean isPrimitive() {
            return type == PlaceholderType.DOLLAR || type == PlaceholderType.BRACKETS;
        }

        public boolean isTrimming() {
            return type == PlaceholderType.TRIM || type == PlaceholderType.TRIM_SHORT || type == PlaceholderType.TRIM_ALT;
        }

        public boolean isStandard() {
            return type == PlaceholderType.DOLLAR || type == PlaceholderType.TRIM || type == PlaceholderType.TRIM_SHORT;
        }

        public boolean isAlternative() {
            return type == PlaceholderType.BRACKETS || type == PlaceholderType.TRIM_ALT;
        }

        public boolean isEscaped() {
            return flags.escaped;
        }

        public Placeholder asEscaped() {
            this.flags.setEscaped(true);
            return reconstruct();
        }

        public Placeholder asNotEscaped() {
            this.flags.setEscaped(false);
            return reconstruct();
        }

        public boolean isReversed() {
            return flags.reversed;
        }

        public Placeholder asReversed() {
            this.flags.setReversed(true);
            return reconstruct();
        }

        public Placeholder asNotReversed() {
            this.flags.setReversed(false);
            return reconstruct();
        }

        public boolean isBifurcatable() {
            return flags.bifurcatable;
        }

        public Placeholder asBifurcatable() {
            this.flags.setBifurcatable(true);
            return reconstruct();
        }

        public Placeholder asNotBifurcatable() {
            this.flags.setBifurcatable(false);
            return reconstruct();
        }

        public PlaceholderType conditional(boolean alt) {
            boolean noLeftGroup = this.properties.leftGroup.operation == CaptureGroupOperation.NONE;
            boolean noRightGroup = this.properties.rightGroup.operation == CaptureGroupOperation.NONE;

            if (noLeftGroup && noRightGroup) return !alt ? PlaceholderType.DOLLAR : PlaceholderType.BRACKETS;
            else if (!alt && (noLeftGroup || noRightGroup)) return PlaceholderType.TRIM_SHORT;
            else return !alt ? PlaceholderType.TRIM : PlaceholderType.TRIM_ALT;
        }

        public Placeholder reconstruct() {
            this.type = conditional(this.isAlternative());
            this.raw = AttachedLabelProcessingUtils.constructRawPlaceholder(this);
            return this;
        }

        public String asDebugString() {
            return debug(raw, type.name()) + " | " + flags.asDebugString() + "\n    - " + properties.asDebugString();
        }
    }

    public static class PlaceholderProperties {
        private CaptureGroup leftGroup;
        private CaptureGroupOperation middleGroupOperation;
        private CaptureGroup rightGroup;

        public PlaceholderProperties(CaptureGroup leftGroup, CaptureGroupOperation middleGroupOperation, CaptureGroup rightGroup) {
            this.leftGroup = leftGroup;
            this.middleGroupOperation = middleGroupOperation;
            this.rightGroup = rightGroup;
        }

        public PlaceholderProperties copy() {
            return new PlaceholderProperties(this.leftGroup.copy(), this.middleGroupOperation, this.rightGroup.copy());
        }

        public CaptureGroup leftGroup() {
            return leftGroup;
        }

        public void setLeftGroup(CaptureGroup leftGroup) {
            this.leftGroup = leftGroup;
        }

        public PlaceholderProperties withLeftGroup(CaptureGroup leftGroup) {
            this.leftGroup = leftGroup;
            return this;
        }

        public CaptureGroupOperation middleGroupOperation() {
            return middleGroupOperation;
        }

        public void setMiddleGroupOperation(CaptureGroupOperation middleGroupOperation) {
            this.middleGroupOperation = middleGroupOperation;
        }

        public PlaceholderProperties withMiddleGroupOperation(CaptureGroupOperation middleGroupOperation) {
            this.middleGroupOperation = middleGroupOperation;
            return this;
        }

        public CaptureGroup rightGroup() {
            return rightGroup;
        }

        public void setRightGroup(CaptureGroup rightGroup) {
            this.rightGroup = rightGroup;
        }

        public PlaceholderProperties withRightGroup(CaptureGroup rightGroup) {
            this.rightGroup = rightGroup;
            return this;
        }

        public String asDebugString() {
            return String.format("{\n        LG = %s\n        MGO = %s\n        RG = %s\n      }",
                    leftGroup.asDebugString(), middleGroupOperation, rightGroup.asDebugString());
        }
    }

    public static class CaptureGroup {
        private CaptureGroupValueType valueType;
        private Number value;
        private CaptureGroupOperation operation;
        private CaptureGroupRounding rounding;

        public CaptureGroup(CaptureGroupValueType valueType, Number value, CaptureGroupOperation operation, CaptureGroupRounding rounding) {
            this.valueType = valueType;
            this.value = value;
            this.operation = operation;
            this.rounding = rounding;
        }

        public CaptureGroup copy() {
            return new CaptureGroup(this.valueType, this.value, this.operation, this.rounding);
        }

        public CaptureGroupValueType valueType() {
            return valueType;
        }

        public void setValueType(CaptureGroupValueType valueType) {
            this.valueType = valueType;
        }

        public CaptureGroup withValueType(CaptureGroupValueType valueType) {
            this.valueType = valueType;
            return this;
        }

        public Number value() {
            return value;
        }

        public void setValue(Number value) {
            this.value = value;
        }

        public CaptureGroup withValue(Number value) {
            this.value = value;
            return this;
        }

        public CaptureGroupOperation operation() {
            return operation;
        }

        public void setOperation(CaptureGroupOperation operation) {
            this.operation = operation;
        }

        public CaptureGroup withOperation(CaptureGroupOperation operation) {
            this.operation = operation;
            return this;
        }

        public CaptureGroupRounding rounding() {
            return rounding;
        }

        public void setRounding(CaptureGroupRounding rounding) {
            this.rounding = rounding;
        }

        public CaptureGroup withRounding(CaptureGroupRounding rounding) {
            this.rounding = rounding;
            return this;
        }

        public boolean isFraction() {
            return valueType != CaptureGroupValueType.CHARS;
        }

        public boolean isInvalid() {
            return valueType == CaptureGroupValueType.CHARS ? value.intValue() < 0 : value.floatValue() > 1.0;
        }

        public String asDebugString() {
            return String.format("{ VT = %s | V = %s | O = %s | R = %s }", valueType, value.toString(), operation, rounding);
        }

    }

    public static class PlaceholderFlags {
        private boolean escaped, reversed, bifurcatable;

        public PlaceholderFlags(boolean escaped, boolean reversed, boolean bifurcatable) {
            this.escaped = escaped;
            this.reversed = reversed;
            this.bifurcatable = bifurcatable;
        }
        public PlaceholderFlags copy() {
            return new PlaceholderFlags(this.escaped, this.reversed, this.bifurcatable);
        }

        public boolean isEscaped() {
            return escaped;
        }

        public void setEscaped(boolean escaped) {
            this.escaped = escaped;
        }

        public PlaceholderFlags withEscaped(boolean escaped) {
            this.escaped = escaped;
            return this;
        }

        public boolean isReversed() {
            return reversed;
        }

        public void setReversed(boolean reversed) {
            this.reversed = reversed;
        }

        public PlaceholderFlags withReversed(boolean reversed) {
            this.reversed = reversed;
            return this;
        }

        public boolean isBifurcatable() {
            return bifurcatable;
        }

        public void setBifurcatable(boolean bifurcatable) {
            this.bifurcatable = bifurcatable;
        }

        public PlaceholderFlags withBifurcatable(boolean bifurcatable) {
            this.bifurcatable = bifurcatable;
            return this;
        }

        public String asDebugString() {
            return String.format("< ESC = %s | REV = %s | BIF = %s >",
                    String.valueOf(escaped).toUpperCase().charAt(0),
                    String.valueOf(reversed).toUpperCase().charAt(0),
                    String.valueOf(bifurcatable).toUpperCase().charAt(0));
        }
    }

    public record PlainPart(String raw, boolean isFormerlyPlaceholder) implements AttachedLabelBreakdownResult {
        public String getString() {
            return raw;
        }

        public boolean isFormerlyPlaceholder() {
            return isFormerlyPlaceholder;
        }

        public int length() {
            return raw.length();
        }

        public String asDebugString() {
            return debug(raw, "PLAIN");
        }
    }

    public record ProcessedInfoPart(String raw, PlaceholderType formerType) implements AttachedLabelBreakdownResult {
        public String getString() {
            return raw;
        }

        public PlaceholderType getFormerType() {
            return formerType;
        }

        public int length() {
            return raw.length();
        }

        public String asDebugString() {
            return debug(raw, "PROCESSED");
        }
    }

    private static String debug(String raw, String type) {
        return String.format("[ %s ]\n  - < %s >", raw, type);
    }
}
