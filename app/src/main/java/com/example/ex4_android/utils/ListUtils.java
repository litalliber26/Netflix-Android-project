package com.example.ex4_android.utils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ListUtils {
    public static <T> void mergeListsWithoutDuplicates(List<T> list1, List<T> list2) {
        Set<T> uniqueElements = new LinkedHashSet<>(list1); // Preserve order and remove duplicates
        uniqueElements.addAll(list2);
        list1.clear();  // Clear the first list
        list1.addAll(uniqueElements); // Add merged unique elements back to list1
    }
}
