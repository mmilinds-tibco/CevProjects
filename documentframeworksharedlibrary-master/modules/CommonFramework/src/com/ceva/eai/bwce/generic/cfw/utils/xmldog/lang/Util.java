package com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang;

import java.util.Arrays;

public class Util {

    /**
     * Returns true if given two objects are same.
     *
     * null values are handled as follows:
     *    null != non-null
     *    null == null
     *
     * Arrays are handled using Arrays.equals(...)
     */
    public static boolean equals(Object obj1, Object obj2) {
        if (obj1 == obj2) {
            return true;
        } else if (obj1 == null || obj2 == null) {
            return false;
        } else if (obj1.getClass().isArray()) {
            if (obj2.getClass().isArray()) {
                if (obj1 instanceof Object[] && obj2 instanceof Object[]) {
                    return Arrays.deepEquals((Object[]) obj1, (Object[]) obj2);
                } else if (obj1 instanceof boolean[] && obj2 instanceof boolean[]) {
                    return Arrays.equals((boolean[]) obj1, (boolean[]) obj2);
                } else if (obj1 instanceof char[] && obj2 instanceof char[]) {
                    return Arrays.equals((char[]) obj1, (char[]) obj2);
                } else if (obj1 instanceof byte[] && obj2 instanceof byte[]) {
                    return Arrays.equals((byte[]) obj1, (byte[]) obj2);
                } else if (obj1 instanceof short[] && obj2 instanceof short[]) {
                    return Arrays.equals((short[]) obj1, (short[]) obj2);
                } else if (obj1 instanceof int[] && obj2 instanceof int[]) {
                    return Arrays.equals((int[]) obj1, (int[]) obj2);
                } else if (obj1 instanceof long[] && obj2 instanceof long[]) {
                    return Arrays.equals((long[]) obj1, (long[]) obj2);
                } else if (obj1 instanceof float[] && obj2 instanceof float[]) {
                    return Arrays.equals((float[]) obj1, (float[]) obj2);
                } else if (obj1 instanceof double[] && obj2 instanceof double[]) {
                    return Arrays.equals((double[]) obj1, (double[]) obj2);
                } else {
                    throw new ImpossibleException("couldn't do equals for" + obj1.getClass().getComponentType().getSimpleName() + "[]");
                }
            } else {
                return false;
            }
        } else {
            return obj1.equals(obj2);
        }
    }

    /**
     * returns true if <code>str</code> is null or
     * it contains only whitespaces.
     * <p>
     * {@link Character#isWhitespace(char)} is used
     * to test for whitespace
     */
    public static boolean isWhitespace(CharSequence str) {
        if (str != null) {
            for (int i = 0; i < str.length(); i++) {
                if (!Character.isWhitespace(str.charAt(i))) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * returns true if <code>str</code> is null or
     * its length is zero
     */
    public static boolean isEmpty(CharSequence str) {
        return str == null || str.length() == 0;
    }
    
    /**
     * tells whether the <code>array</code> contains the given <code>item</code>
     *
     * @param array     object array, can be null
     * @param item      item to be searched, can be null
     * @return          false if array is null, or item is not found
     *                  otherwize returns true;
     */
    public static <T, S extends T> boolean contains(T array[], S item){
        return indexOf(array, item)!=-1;
    }

    /**
     * Returns first index of {@code item} in given {@code array}
     *
     * @param array     object array, can be null
     * @param item      item to be searched, can be null
     * @return          -1 if array is null, or the item is not found.
     *                  Otherwise returns first index of item in array
     *
     * @see #indexOf(Object[], Object, int) 
     */
    public static <T, S extends T> int indexOf(T array[], S item){
        return indexOf(array, item, 0);
    }

    /**
     * returns first index of <code>item<code> in given <code>array</code> starting
     * from <code>fromIndex</code>(inclusive)
     *
     * @param array     object array, can be null
     * @param item      item to be searched, can be null
     * @param fromIndex index(inclusive) from which search happens.
     * @return          -1 if array is null, or the item is not found
     *                  otherwize returns first index of item in array
     */
    public static <T, S extends T> int indexOf(T array[], S item, int fromIndex){
        if(array==null)
            return -1;

        for(int i=fromIndex; i<array.length; i++){
            if(Util.equals(array[i], item))
                return i;
        }
        return -1;
    }    
}
