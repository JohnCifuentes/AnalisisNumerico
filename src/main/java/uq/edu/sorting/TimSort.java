package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementacion manual de TimSort para HistoricalPriceResponseDTO.
 * Criterio: timestamp ascendente; si empata, close ascendente.
 */
public class TimSort {

    private static final int MIN_MERGE = 32;

    /**
     * Ordena una lista de HistoricalPriceResponseDTO con TimSort sin modificar la lista original.
     */
    public List<HistoricalPriceResponseDTO> timSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        // Se trabaja sobre una copia para no alterar el orden de la lista de entrada.
        List<HistoricalPriceResponseDTO> work = new ArrayList<>(prices);
        int n = work.size();

        if (n < 2) {
            return work;
        }

        int minRun = minRunLength(n);

        // Pilas de runs como en TimSort: base y longitud de cada run detectada.
        List<Integer> runBase = new ArrayList<>();
        List<Integer> runLen = new ArrayList<>();

        int lo = 0;
        while (lo < n) {
            int currentRunLen = countRunAndMakeAscending(work, lo, n);

            // Si el run es pequeno, se extiende hasta minRun con insertion sort.
            if (currentRunLen < minRun) {
                int force = Math.min(minRun, n - lo);
                binaryInsertionSort(work, lo, lo + force, lo + currentRunLen);
                currentRunLen = force;
            }

            runBase.add(lo);
            runLen.add(currentRunLen);
            mergeCollapse(work, runBase, runLen);

            lo += currentRunLen;
        }

        mergeForceCollapse(work, runBase, runLen);
        return work;
    }

    private int minRunLength(int n) {
        int r = 0;
        while (n >= MIN_MERGE) {
            r |= (n & 1);
            n >>= 1;
        }
        return n + r;
    }

    /**
     * Detecta run natural (ascendente o descendente). Si es descendente, lo invierte.
     */
    private int countRunAndMakeAscending(List<HistoricalPriceResponseDTO> a, int lo, int hi) {
        int runHi = lo + 1;
        if (runHi == hi) {
            return 1;
        }

        if (compare(a.get(runHi), a.get(lo)) < 0) {
            // Run descendente: avanzar y luego invertir para dejarlo ascendente.
            runHi++;
            while (runHi < hi && compare(a.get(runHi), a.get(runHi - 1)) < 0) {
                runHi++;
            }
            reverseRange(a, lo, runHi);
        } else {
            // Run ascendente: avanzar mientras siga en orden no-decreciente.
            runHi++;
            while (runHi < hi && compare(a.get(runHi), a.get(runHi - 1)) >= 0) {
                runHi++;
            }
        }

        return runHi - lo;
    }

    private void reverseRange(List<HistoricalPriceResponseDTO> a, int lo, int hi) {
        hi--;
        while (lo < hi) {
            Collections.swap(a, lo++, hi--);
        }
    }

    /**
     * Insertion sort binario sobre [lo, hi). start es el primer indice potencialmente desordenado.
     */
    private void binaryInsertionSort(List<HistoricalPriceResponseDTO> a, int lo, int hi, int start) {
        if (start == lo) {
            start++;
        }

        for (int i = start; i < hi; i++) {
            HistoricalPriceResponseDTO pivot = a.get(i);

            int left = lo;
            int right = i;
            while (left < right) {
                int mid = (left + right) >>> 1;
                if (compare(pivot, a.get(mid)) < 0) {
                    right = mid;
                } else {
                    left = mid + 1;
                }
            }

            for (int j = i; j > left; j--) {
                a.set(j, a.get(j - 1));
            }
            a.set(left, pivot);
        }
    }

    /**
     * Mantiene invariantes de la pila de runs y hace merges cuando corresponde.
     */
    private void mergeCollapse(List<HistoricalPriceResponseDTO> a, List<Integer> runBase, List<Integer> runLen) {
        while (runLen.size() > 1) {
            int n = runLen.size() - 2;

            if (n > 0 && runLen.get(n - 1) <= runLen.get(n) + runLen.get(n + 1)) {
                if (runLen.get(n - 1) < runLen.get(n + 1)) {
                    n--;
                }
                mergeAt(a, runBase, runLen, n);
            } else if (runLen.get(n) <= runLen.get(n + 1)) {
                mergeAt(a, runBase, runLen, n);
            } else {
                break;
            }
        }
    }

    /**
     * Al final, fusiona todos los runs pendientes hasta quedar uno solo.
     */
    private void mergeForceCollapse(List<HistoricalPriceResponseDTO> a, List<Integer> runBase, List<Integer> runLen) {
        while (runLen.size() > 1) {
            int n = runLen.size() - 2;
            if (n > 0 && runLen.get(n - 1) < runLen.get(n + 1)) {
                n--;
            }
            mergeAt(a, runBase, runLen, n);
        }
    }

    /**
     * Fusiona run i y run i+1 manualmente.
     */
    private void mergeAt(List<HistoricalPriceResponseDTO> a, List<Integer> runBase, List<Integer> runLen, int i) {
        int base1 = runBase.get(i);
        int len1 = runLen.get(i);
        int base2 = runBase.get(i + 1);
        int len2 = runLen.get(i + 1);

        runLen.set(i, len1 + len2);

        if (i == runLen.size() - 3) {
            runBase.set(i + 1, runBase.get(i + 2));
            runLen.set(i + 1, runLen.get(i + 2));
        }

        runBase.remove(runBase.size() - 1);
        runLen.remove(runLen.size() - 1);

        merge(a, base1, len1, base2, len2);
    }

    /**
     * Merge estable de dos segmentos consecutivos [base1, base1+len1) y [base2, base2+len2).
     */
    private void merge(List<HistoricalPriceResponseDTO> a, int base1, int len1, int base2, int len2) {
        List<HistoricalPriceResponseDTO> left = new ArrayList<>(len1);
        for (int i = 0; i < len1; i++) {
            left.add(a.get(base1 + i));
        }

        int i = 0;
        int j = base2;
        int dest = base1;
        int rightEnd = base2 + len2;

        while (i < len1 && j < rightEnd) {
            if (compare(left.get(i), a.get(j)) <= 0) {
                a.set(dest++, left.get(i++));
            } else {
                a.set(dest++, a.get(j++));
            }
        }

        while (i < len1) {
            a.set(dest++, left.get(i++));
        }
    }

    /**
     * Comparador central del criterio:
     * 1) timestamp ascendente
     * 2) close ascendente (null al final)
     */
    private int compare(HistoricalPriceResponseDTO p1, HistoricalPriceResponseDTO p2) {
        LocalDateTime t1 = p1.getTimestamp();
        LocalDateTime t2 = p2.getTimestamp();

        int byDate = t1.compareTo(t2);
        if (byDate != 0) {
            return byDate;
        }

        BigDecimal c1 = p1.getClose();
        BigDecimal c2 = p2.getClose();

        if (c1 == null && c2 == null) {
            return 0;
        }
        if (c1 == null) {
            return 1;
        }
        if (c2 == null) {
            return -1;
        }

        return c1.compareTo(c2);
    }

}
