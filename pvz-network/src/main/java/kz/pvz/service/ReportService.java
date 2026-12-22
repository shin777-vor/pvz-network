package kz.pvz.service;

import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelStatus;
import kz.pvz.model.ParcelType;
import kz.pvz.model.PickupPoint;
import kz.pvz.model.PickupPointSummary;
import kz.pvz.model.TypeSummary;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    public List<PickupPointSummary> buildPickupPointSummaries(List<PickupPoint> points) {
        List<PickupPointSummary> rows = new ArrayList<>();
        for (PickupPoint point : points) {
            List<Parcel> assigned = point.getParcels();
            int ready = 0;
            int issued = 0;
            double totalFee = 0.0;
            for (Parcel parcel : assigned) {
                if (parcel.getStatus() == ParcelStatus.READY) {
                    ready++;
                } else if (parcel.getStatus() == ParcelStatus.ISSUED) {
                    issued++;
                }
                totalFee += parcel.calculateTotalFee();
            }
            double loadPercent = point.getCapacity() > 0 ? (ready * 100.0) / point.getCapacity() : 0.0;
            rows.add(new PickupPointSummary(
                    point.getCode(), point.getName(), point.getCity(),
                    assigned.size(), ready, issued, totalFee, loadPercent
            ));
        }
        return rows;
    }

    public List<TypeSummary> buildTypeSummaries(List<Parcel> parcels) {
        Map<ParcelType, List<Parcel>> byType = new EnumMap<>(ParcelType.class);
        for (ParcelType type : ParcelType.values()) {
            byType.put(type, new ArrayList<>());
        }
        for (Parcel parcel : parcels) {
            byType.get(parcel.getType()).add(parcel);
        }

        List<TypeSummary> rows = new ArrayList<>();
        for (ParcelType type : ParcelType.values()) {
            List<Parcel> group = byType.get(type);
            double sumWeight = 0.0;
            double sumFee = 0.0;
            for (Parcel parcel : group) {
                sumWeight += parcel.getWeightKg();
                sumFee += parcel.calculateTotalFee();
            }
            double avgWeight = group.isEmpty() ? 0.0 : sumWeight / group.size();
            rows.add(new TypeSummary(type, group.size(), avgWeight, sumFee));
        }
        return rows;
    }

    public void exportSummaryCsv(File file, List<PickupPointSummary> pointSummaries,
                                 List<TypeSummary> typeSummaries) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            writer.write('\uFEFF');
            writer.write("Сводка по пунктам выдачи заказов");
            writer.newLine();
            writer.write("Код;Название;Город;Всего посылок;Готово к выдаче;Выдано;Сумма (тг);Загрузка (%)");
            writer.newLine();
            for (PickupPointSummary row : pointSummaries) {
                writer.write(String.format("%s;%s;%s;%d;%d;%d;%.2f;%.1f",
                        csv(row.getCode()), csv(row.getName()), csv(row.getCity()),
                        row.getTotalCount(), row.getReadyCount(), row.getIssuedCount(),
                        row.getTotalFeeKzt(), row.getLoadPercent()));
                writer.newLine();
            }
            writer.newLine();
            writer.write("Сводка по типам посылок");
            writer.newLine();
            writer.write("Тип;Количество;Средний вес (кг);Сумма (тг)");
            writer.newLine();
            for (TypeSummary row : typeSummaries) {
                writer.write(String.format("%s;%d;%.2f;%.2f",
                        csv(row.getType().getDisplayName()), row.getCount(),
                        row.getAverageWeightKg(), row.getTotalFeeKzt()));
                writer.newLine();
            }
        }
    }

    private String csv(String text) {
        if (text == null) return "";
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
