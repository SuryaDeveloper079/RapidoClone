package com.svsgo.book.repository;

import com.svsgo.book.entity.Ride;
import com.svsgo.book.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    List<Ride> findByCustomerOrderByCreatedAtDesc(User customer);

    List<Ride> findByDriverOrderByCreatedAtDesc(User driver);

    List<Ride> findByStatus(Ride.RideStatus status);
}