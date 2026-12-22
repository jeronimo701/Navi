package ru.jeronimo701.webshelf;
/** Small, deliberately symmetric spacing around header/labels. */
final class CategorySpacingPolicy {
 static final int GLOW_DP=10,HEADER_GAP=5,GROUP_PADDING=3,GROUP_GAP=6;
 static int minimumCell(int iconArea){return Math.max(48,iconArea+22);}
 static int headerToIcon(int topPadding){return HEADER_GAP+topPadding;}
 static int labelToNextHeader(int labelBottomPadding){return labelBottomPadding+2*GROUP_PADDING+GROUP_GAP;}
}
