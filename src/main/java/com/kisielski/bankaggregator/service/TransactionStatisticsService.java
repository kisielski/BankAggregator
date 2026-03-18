package com.kisielski.bankaggregator.service;

import com.kisielski.bankaggregator.dto.stats.TransactionStatsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.GroupOperation;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionStatisticsService
{
    private final MongoTemplate mongoTemplate;

    public List<TransactionStatsDto> getStatistics( String groupBy, String category, String iban, Integer month,
                                                    Integer year) {
        Criteria criteria = new Criteria();
        if(category != null) criteria.and( "category" ).is(category);
        if(iban != null) criteria.and( "iban" ).is(iban);
        if(year != null) criteria.and( "year" ).is(year);
        if(month != null) criteria.and( "month" ).is(month);

        MatchOperation match = Aggregation.match( criteria );

        String groupByField = switch( groupBy.toLowerCase() ) {
            case "category" -> "category";
            case "iban" -> "iban";
            case "month" -> "month";
            default -> throw new IllegalArgumentException("Invalid groupBy field. Use: category, iban, or month");
        };

        GroupOperation group = Aggregation.group( groupByField )
                .count().as("transactionCount")
                .sum("amount").as( "totalAmount" );

        Aggregation aggregation = Aggregation.newAggregation(match, group);

        AggregationResults<TransactionStatsDto> results = mongoTemplate.aggregate(
                aggregation, "transactions", TransactionStatsDto.class
        );

        return results.getMappedResults();
    }
}
