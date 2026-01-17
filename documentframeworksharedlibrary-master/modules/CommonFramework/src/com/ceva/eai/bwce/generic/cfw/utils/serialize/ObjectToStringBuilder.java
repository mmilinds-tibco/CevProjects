package com.ceva.eai.bwce.generic.cfw.utils.serialize;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.util.Collection;

/**
 *
 * @author nlou
 */
public class ObjectToStringBuilder {

    private final Object obj;
    private Class<?> upToClass = null;
    private final StringBuilder sb = new StringBuilder();
    
    static public ObjectToStringBuilder buildString(Object obj) {
        ObjectToStringBuilder builder = new ObjectToStringBuilder(obj);
        return builder;
    }

    public ObjectToStringBuilder(Object obj) {
        this.obj = obj;
    }

    public Object getObject() {
        return obj;
    }

    public Class<?> getUpToClass() {
        return this.upToClass;
    }

    protected Object getValue(final Field field) throws IllegalArgumentException, IllegalAccessException {
        return field.get(this.getObject());
    }

    public void setUpToClass(final Class<?> clazz) {
        if (clazz != null) {
            final Object object = getObject();
            if (object != null && !clazz.isInstance(object)) {
                throw new IllegalArgumentException("Specified class is not a superclass of the object");
            }
        }
        this.upToClass = clazz;
    }

    @SuppressWarnings("rawtypes")
	protected void append(String fieldName, Object fieldValue) {
        if (fieldValue != null) {
            if (fieldValue instanceof Collection && ((Collection)fieldValue).isEmpty()) {
                return;
            }
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(fieldName).append(":").append(fieldValue);
        }
    }

    protected void appendFieldsIn(final Class<?> clazz) {
        if (clazz.isArray()) {
            return;
        }
        final Field[] fields = clazz.getDeclaredFields();
        AccessibleObject.setAccessible(fields, true);
        for (final Field field : fields) {
            final String fieldName = field.getName();
            try {
                final Object fieldValue = this.getValue(field);
                this.append(fieldName, fieldValue);
            } catch (final IllegalAccessException ex) {
                throw new InternalError(String.format("Unexpected IllegalAccessException: %s", ex.getMessage()));
            }
        }
    }

    @Override
    public String toString() {
        if (this.getObject() == null) {
            return "";
        }
        Class<?> clazz = this.getObject().getClass();
        this.appendFieldsIn(clazz);
        while (clazz.getSuperclass() != null && clazz != this.getUpToClass()) {
            clazz = clazz.getSuperclass();
            this.appendFieldsIn(clazz);
        }
        return sb.toString();// super.toString();
    }
}
