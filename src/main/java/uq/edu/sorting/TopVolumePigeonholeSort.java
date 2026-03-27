package uq.edu.sorting;

import uq.edu.dto.HistoricalPriceResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pigeonhole Sort adaptado para obtener los 15 dias con mayor volumen
 * y retornarlos en orden ascendente por volumen.
 */
public class TopVolumePigeonholeSort {

    private static final int TOP_DAYS = 15;

    public List<HistoricalPriceResponseDTO> topFifteenHighestVolumeAscending(List<HistoricalPriceResponseDTO> prices) {
        if (prices == null || prices.isEmpty()) {
            return new ArrayList<>();
        }

        List<HistoricalPriceResponseDTO> candidates = new ArrayList<>();
        for (HistoricalPriceResponseDTO price : prices) {
            if (price != null && price.getTimestamp() != null && price.getVolume() != null) {
                candidates.add(price);
            }
        }

        if (candidates.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> uniqueVolumes = new ArrayList<>();
        for (HistoricalPriceResponseDTO price : candidates) {
            long key = price.getVolume();
            int index = lowerBound(uniqueVolumes, key);
            if (index == uniqueVolumes.size() || !uniqueVolumes.get(index).equals(key)) {
                uniqueVolumes.add(index, key);
            }
        }

        List<List<HistoricalPriceResponseDTO>> holes = new ArrayList<>(uniqueVolumes.size());
        for (int i = 0; i < uniqueVolumes.size(); i++) {
            holes.add(new ArrayList<>());
        }

        for (HistoricalPriceResponseDTO price : candidates) {
            long key = price.getVolume();
            int holeIndex = lowerBound(uniqueVolumes, key);
            holes.get(holeIndex).add(price);
        }

        List<HistoricalPriceResponseDTO> selected = new ArrayList<>(Math.min(TOP_DAYS, candidates.size()));
        for (int i = holes.size() - 1; i >= 0 && selected.size() < TOP_DAYS; i--) {
            List<HistoricalPriceResponseDTO> hole = holes.get(i);
            insertionSortByTimestampAndClose(hole);

            for (HistoricalPriceResponseDTO item : hole) {
                if (selected.size() == TOP_DAYS) {
                    break;
                }
                selected.add(item);
            }
        }

        insertionSortByVolumeAscending(selected);
        return selected;
    }

    private int lowerBound(List<Long> sortedValues, long target) {
        int left = 0;
        int right = sortedValues.size();

        while (left < right) {
            int mid = (left + right) >>> 1;
            if (sortedValues.get(mid) < target) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }

        return left;
    }

    private void insertionSortByTimestampAndClose(List<HistoricalPriceResponseDTO> values) {
        for (int i = 1; i < values.size(); i++) {
            HistoricalPriceResponseDTO pivot = values.get(i);
            int j = i - 1;

            while (j >= 0 && compareByTimestampAndClose(values.get(j), pivot) > 0) {
                values.set(j + 1, values.get(j));
                j--;
            }

            values.set(j + 1, pivot);
        }
    }

    private void insertionSortByVolumeAscending(List<HistoricalPriceResponseDTO> values) {
        for (int i = 1; i < values.size(); i++) {
            HistoricalPriceResponseDTO pivot = values.get(i);
            int j = i - 1;

            while (j >= 0 && compareByVolumeAscending(values.get(j), pivot) > 0) {
                values.set(j + 1, values.get(j));
                j--;
            }

            values.set(j + 1, pivot);
        }
    }

    private int compareByVolumeAscending(HistoricalPriceResponseDTO left, HistoricalPriceResponseDTO right) {
        int byVolume = Long.compare(left.getVolume(), right.getVolume());
        if (byVolume != 0) {
            return byVolume;
        }

        return compareByTimestampAndClose(left, right);
    }

    private int compareByTimestampAndClose(HistoricalPriceResponseDTO left, HistoricalPriceResponseDTO right) {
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
}