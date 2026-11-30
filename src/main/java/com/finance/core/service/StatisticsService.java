package com.finance.core.service;

import com.finance.core.model.StatsFilter;
import com.finance.core.model.Summary;
import com.finance.core.model.Transaction;
import java.util.List;

public interface StatisticsService {

    Summary summarize(String login, StatsFilter filter);

    List<Transaction> history(String login, StatsFilter filter);
}
