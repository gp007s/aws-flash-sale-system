package edu.umass.flashsale.repository;

import edu.umass.flashsale.model.OrderFulfillmentData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderFulfillmentRepository extends JpaRepository<OrderFulfillmentData, Long> {

}
