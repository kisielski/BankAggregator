package com.kisielski.bankaggregator.repository;

import com.kisielski.bankaggregator.entity.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String>
{
}
