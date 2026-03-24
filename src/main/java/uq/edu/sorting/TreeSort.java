package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion manual de Tree Sort usando un Binary Search Tree.
 * Criterio: timestamp ascendente; si empata, close ascendente (null al final).
 */
public class TreeSort {

    /**
     * Ordena una lista sin modificar la lista original.
     */
    public List<HistoricalPriceResponseDTO> treeSort(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        Node root = null;

        // Inserta cada elemento en el BST manual.
        for (HistoricalPriceResponseDTO price : prices) {
            root = insert(root, price);
        }

        // Recorrido in-order produce la lista ordenada.
        List<HistoricalPriceResponseDTO> sorted = new ArrayList<>(prices.size());
        inOrder(root, sorted);
        return sorted;
    }

    private Node insert(Node root, HistoricalPriceResponseDTO value) {
        if (root == null) {
            return new Node(value);
        }

        if (compare(value, root.value) < 0) {
            root.left = insert(root.left, value);
        } else {
            // Duplicados y mayores van a la derecha para mantener todos los elementos.
            root.right = insert(root.right, value);
        }

        return root;
    }

    private void inOrder(Node node, List<HistoricalPriceResponseDTO> output) {
        if (node == null) {
            return;
        }

        inOrder(node.left, output);
        output.add(node.value);
        inOrder(node.right, output);
    }

    /**
     * 1) timestamp ascendente
     * 2) close ascendente (null al final)
     */
    private int compare(HistoricalPriceResponseDTO left, HistoricalPriceResponseDTO right) {
        LocalDateTime leftTimestamp = left.getTimestamp();
        LocalDateTime rightTimestamp = right.getTimestamp();

        int byTimestamp = leftTimestamp.compareTo(rightTimestamp);
        if (byTimestamp != 0) {
            return byTimestamp;
        }

        BigDecimal leftClose = left.getClose();
        BigDecimal rightClose = right.getClose();

        if (leftClose == null && rightClose == null) {
            return 0;
        }
        if (leftClose == null) {
            return 1;
        }
        if (rightClose == null) {
            return -1;
        }

        return leftClose.compareTo(rightClose);
    }

    private static class Node {
        private final HistoricalPriceResponseDTO value;
        private Node left;
        private Node right;

        private Node(HistoricalPriceResponseDTO value) {
            this.value = value;
        }
    }
}
