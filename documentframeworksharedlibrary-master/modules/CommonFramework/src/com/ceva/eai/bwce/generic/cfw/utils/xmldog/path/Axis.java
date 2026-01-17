package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path;

/**
 * This class contains constants to specify type axis.
 *
*/
public class Axis{
    public static final int MAX                = 7;

    public static final int NAMESPACE          = 0;
    public static final int ATTRIBUTE          = 1;
    public static final int CHILD              = 2;
    public static final int DESCENDANT         = 3;
    public static final int FOLLOWING_SIBLING  = 4;
    public static final int FOLLOWING          = 5;

    public static final int MAX_TRACKED        = MAX - 2;

    /**
     * The following axises are not tracked by EventID.
     * SELF                 - immediatly resolved as it always hits only current eventID
     * DESCENDANT_OR_SELF   - is translated to DESCENDANT for tracking, after SELF part is processed
     *
     * always ensure that the axises that are not tracked by EventID as at last
     */
    public static final int DESCENDANT_OR_SELF = 6;
    public static final int SELF               = 7;

    /*
    public static final int PARENT             = 8;
    public static final int ANCESTOR           = 9;
    public static final int PRECEDING_SIBLING  = 10;
    public static final int PRECEDING          = 11;
    public static final int ANCESTOR_OR_SELF   = 12;
    */

    /**
     * Display names of axises in order.
     * Used only for debugging
     */
    public static final String names[] = {
        "namespace",
        "attribute",
        "child",
        "descendant",
        "following-sibling",
        "following",
        "descendant-or-self",
        "self",
    };
}
