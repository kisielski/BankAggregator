package com.kisielski.bankaggregator.repository;

import com.kisielski.bankaggregator.entity.ImportStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ImportStatusRepository extends MongoRepository<ImportStatus, String>
{
}
