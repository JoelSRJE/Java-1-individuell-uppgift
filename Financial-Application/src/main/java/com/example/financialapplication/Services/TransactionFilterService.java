package Services;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.IsoFields;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.financialapplication.Models.Transaction;

public class TransactionFilterService {
    // By year
    public Map<Integer, List<Transaction>> filterByYear(List<Transaction> transactions) {
        return transactions.stream().collect(Collectors.groupingBy(
                transaction -> transaction.getDate().getYear()
        ));
    }

    // By month
    public Map<YearMonth, List<Transaction>> filterByMonth(List<Transaction> transactions) {
        return transactions.stream().collect(Collectors.groupingBy(
                transaction -> YearMonth.from(transaction.getDate())
        ));
    }

    // By week
    public Map<String, List<Transaction>> filterByWeek(List<Transaction> transactions) {
        return transactions.stream().collect(Collectors.groupingBy(
                transaction -> {
                    int year = transaction.getDate().getYear();
                    int week = transaction.getDate().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
                    return year + "-W" + week;
                }
        ));
    }

    // By day
    public Map<LocalDate, List<Transaction>> filterByDay(List<Transaction> transactions) {
        return transactions.stream().collect(Collectors.groupingBy(
                Transaction::getDate
        ));
    }
}
