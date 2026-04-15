package jdbc;

import model.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface Database extends JpaRepository<Log, Long> {
    
    List<Log> findAllByOrderByTimestampDesc();
}
