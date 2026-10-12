package com.example.ecommerce.Service;

import com.example.ecommerce.Repo.PaymentRepository;
import com.example.ecommerce.dto.MonthAndAmount;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Transactional
    public Long getTotalIncome(){
        return paymentRepository.findByAmountCount("PAID");
    }

    @Transactional
    public List<List<LocalDateTime>> getLastMonthDate(int lastMonth){
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN); // 00:00:00

        List<List<LocalDateTime>> threeMonth = new ArrayList<>();

        for (int i = lastMonth; i >= 0; i--) {
            LocalDateTime targetMonth = todayStart.minusMonths(i);
            List<LocalDateTime> month = new ArrayList<>();

            // First day of the month at 00:00:00
            month.add(targetMonth.with(TemporalAdjusters.firstDayOfMonth()));

            if (i == 0) {
                // Current month up to right now
                month.add(LocalDateTime.now());
            } else {
                // Past month end date at 23:59:59
                month.add(targetMonth.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX));
            }

            threeMonth.add(month);
        }
        return threeMonth;
    }

    @Transactional
    @Cacheable(value = "account_dashboard")
    public List<MonthAndAmount> getFromTODateOrder(List<List<LocalDateTime>> months) {
        List<MonthAndAmount> data = new ArrayList<>();

        for (List<LocalDateTime> singleMonth : months) {

            String monthName = singleMonth.get(0).getMonth().name() + " " + singleMonth.get(0).getYear();

            Double totalAmount = paymentRepository.findPaymentTotalbyDate(
                    singleMonth.get(0),
                    singleMonth.get(1)
            );

            data.add(new MonthAndAmount(monthName , totalAmount));
        }
        double previousAmount = data.get(0).getAmount();
        data.get(0).setDifferent(0.0);

        for (int i = 1; i < data.size(); i++) {
            double currentAmount = data.get(i).getAmount();

            double diffPercentage = currentAmount - previousAmount;
            data.get(i).setDifferent(diffPercentage);

            previousAmount = currentAmount;
        }

        return data;
    }
}
