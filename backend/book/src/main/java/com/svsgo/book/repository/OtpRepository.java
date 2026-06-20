// package com.svsgo.book.repository;

// import com.svsgo.book.entity.OtpRecord;
// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Modifying;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.stereotype.Repository;
// import org.springframework.transaction.annotation.Transactional;
// import java.util.Optional;

// @Repository
// public interface OtpRepository extends JpaRepository<OtpRecord, Long> {

//     Optional<OtpRecord> findTopByMobileAndUsedFalseOrderByCreatedAtDesc(String mobile);

//     @Modifying
//     @Transactional
//     @Query("UPDATE OtpRecord o SET o.used = true WHERE o.mobile = :mobile")
//     void markAllUsedByMobile(String mobile);

// }

package com.svsgo.book.repository;

import com.svsgo.book.entity.OtpRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<OtpRecord, Long> {

    Optional<OtpRecord> findTopByMobileAndUsedFalseOrderByCreatedAtDesc(String mobile);

    @Modifying
    @Transactional
    @Query("UPDATE OtpRecord o SET o.used = true WHERE o.mobile = :mobile")
    void markAllUsedByMobile(String mobile);
}