
package sip_allocation_engine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sip_allocation_engine.entity.Fund;
import sip_allocation_engine.entity.FundNAV;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FundNAVRepository extends JpaRepository<FundNAV, Long> {

    // Existing methods
    Optional<FundNAV> findByFundAndNavDate(
            Fund fund,
            LocalDate navDate
    );

    Optional<FundNAV> findTopByFundOrderByNavDateDesc(Fund fund);



    List<FundNAV> findAllByOrderByNavDateAsc();

    List<FundNAV> findByFund_SymbolOrderByNavDateAsc(String symbol);

    Optional<FundNAV> findByFund_SymbolAndNavDate(
            String symbol,
            LocalDate navDate
    );
}
