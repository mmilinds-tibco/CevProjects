package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

/**
 * The root interface in expression hierarchy.
 *
 */
public abstract class Constraint{
    /**
     * There are few subclasses of Constraint which are sigletons.
     * These subclasses always use same id across xmldog instances.
     * The following constants are used for those subclasses respectively.
     */
    public static final int ID_NODE       = 0; /** used by {@link jlibs.xml.sax.dog.path.tests.Node} **/
    public static final int ID_PARENTNODE = 1; /** used by {@link jlibs.xml.sax.dog.path.tests.ParentNode} **/
    public static final int ID_ELEMENT    = 2; /** used by {@link jlibs.xml.sax.dog.path.tests.Element} **/
    public static final int ID_STAR       = 3; /** used by {@link jlibs.xml.sax.dog.path.tests.Star} **/
    public static final int ID_TEXT       = 4; /** used by {@link jlibs.xml.sax.dog.path.tests.Text} **/
    public static final int ID_COMMENT    = 5; /** used by {@link jlibs.xml.sax.dog.path.tests.Comment} **/
    public static final int ID_PI         = 6; /** used by {@link jlibs.xml.sax.dog.path.tests.PI} **/

    /**
     * the ids of constraints which are non-singletons
     * start from ID_START(inclusive)
     */
    public static final int ID_START      = 7;

    /**
     * each constraint instance in a xmldog is assigned a unique id by
     * {@link com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.XPathParser XPathParser}.
     * this unique id is used as hascode for fast lookup.
     */
    public final int id;

    protected Constraint(int id){
        this.id = id;
    }

    public abstract boolean matches(Event event);

    @Override
    public final int hashCode(){
        return id;
    }
}
