package oy.tol.tira.books;

import java.util.Comparator;
import java.util.function.Predicate;

public class Algorithms {

   private Algorithms() {
   }

   public static <T> void swap(T[] array, int first, int second) {
      T temp = array[first];
      array[first] = array[second];
      array[second] = temp;
   }

   public static <T> void reverse(T[] array) {
      int i = 0;
      while (i < array.length / 2) {
         swap(array, i, array.length - i - 1);
         i++;
      }
   }

   public static <T extends Comparable<T>> void sort(T[] array) {
      for (int i = 1; i < array.length; i++) {
         int j = i;
         while (j > 0 && array[j].compareTo(array[j - 1]) < 0) {
            swap(array, j, j - 1);
            j--;
         }
      }
   }

   public static <T> void sortWithComparator(T[] array, Comparator<T> comparator) {
      for (int i = 1; i < array.length; i++) {
         int j = i;
         while (j > 0 && comparator.compare(array[j], array[j - 1]) < 0) {
            swap(array, j, j - 1);
            j--;
         }
      }
   }

   public static <T extends Comparable<T>> int binarySearch(T aValue, T[] fromArray, int fromIndex, int toIndex) {
      int low = fromIndex;
      int high = toIndex;
      while (low <= high) {
         int middle = low + (high - low) / 2;
         int comparison = aValue.compareTo(fromArray[middle]);
         if (comparison == 0) {
            return middle;
         } else if (comparison < 0) {
            high = middle - 1;
         } else {
            low = middle + 1;
         }
      }
      return -1;
   }

   public static <E extends Comparable<E>> void fastSort(E[] array) {
      quickSort(array, 0, array.length - 1);
   }

   public static <E extends Comparable<E>> void quickSort(E[] array, int begin, int end) {
      if (begin < end) {
         int pivotIndex = partition(array, begin, end);
         quickSort(array, begin, pivotIndex - 1);
         quickSort(array, pivotIndex + 1, end);
      }
   }

   private static <E extends Comparable<E>> int partition(E[] array, int begin, int end) {
      int middle = begin + (end - begin) / 2;
      swap(array, middle, end);
      E pivot = array[end];
      int i = begin - 1;
      for (int j = begin; j < end; j++) {
         if (array[j].compareTo(pivot) <= 0) {
            i++;
            swap(array, i, j);
         }
      }
      swap(array, i + 1, end);
      return i + 1;
   }

   public static <T> int partitionByRule(T[] array, int count, Predicate<T> rule) {
      int index = 0;
      for (; index < count; index++) {
         if (rule.test(array[index])) {
            break;
         }
      }
      if (index >= count) {
         return count;
      }
      int nextIndex = index + 1;
      while (nextIndex != count) {
         if (!rule.test(array[nextIndex])) {
            swap(array, index, nextIndex);
            index++;
         }
         nextIndex++;
      }
      return index;
   }
}
