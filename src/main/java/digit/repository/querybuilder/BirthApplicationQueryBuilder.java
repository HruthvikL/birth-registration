package digit.repository.querybuilder;

import digit.web.models.BirthApplicationSearchCriteria;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Component
public class BirthApplicationQueryBuilder {

    private static final String BASE_BTR_QUERY = " SELECT btr.id as bid, btr.tenant_id as btenantid, btr.application_number as bapplicationnumber, btr.status as bstatus, btr.baby_first_name as bbabyfirstname, btr.baby_last_name as bbabylastname, btr.father_uuid as bfatherid, btr.mother_uuid as bmotherid, btr.doctor_name as bdoctorname, btr.hospital_name as bhospitalname, btr.place_of_birth as bplaceofbirth, btr.time_of_birth as btimeofbirth, btr.created_by as bcreatedby, btr.last_modified_by as blastmodifiedby, btr.created_time as bcreatedtime, btr.last_modified_time as blastmodifiedtime, ";

    private static final String ADDRESS_SELECT_QUERY = " add.id as aid, add.tenant_id as atenantid, add.address as aaddress, add.city as acity, add.pin_code as apincode, add.registration_id as aregistrationid ";

    private static final String FROM_TABLES = " FROM eg_bt_registration btr LEFT JOIN eg_bt_address add ON btr.id = add.registration_id ";

    private final String ORDERBY_CREATEDTIME = " ORDER BY btr.created_time DESC ";

    /**
     *
     * @param criteria
     * @param preparedStmtList
     * @return query
     */
    public String getBirthApplicationSearchQuery(BirthApplicationSearchCriteria criteria,
            List<Object> preparedStmtList) {
        StringBuilder query = new StringBuilder(BASE_BTR_QUERY);
        query.append(ADDRESS_SELECT_QUERY);
        query.append(FROM_TABLES);

        if (!ObjectUtils.isEmpty(criteria.getTenantId())) {
            addClauseIfRequired(query, preparedStmtList);
            query.append(" btr.tenant_id = ? ");
            preparedStmtList.add(criteria.getTenantId());
        }
        if (!ObjectUtils.isEmpty(criteria.getStatus())) {
            addClauseIfRequired(query, preparedStmtList);
            query.append(" btr.status = ? ");
            preparedStmtList.add(criteria.getStatus());
        }
        if (!CollectionUtils.isEmpty(criteria.getIds())) {
            addClauseIfRequired(query, preparedStmtList);
            query.append(" btr.id IN ( ").append(createQuery(criteria.getIds())).append(" ) ");
            addToPreparedStatement(preparedStmtList, criteria.getIds());
        }
        if (!ObjectUtils.isEmpty(criteria.getApplicationNumber())) {
            addClauseIfRequired(query, preparedStmtList);
            query.append(" btr.application_number = ? ");
            preparedStmtList.add(criteria.getApplicationNumber());
        }

        // order birth registration applications based on their createdtime in latest
        // first manner
        query.append(ORDERBY_CREATEDTIME);

        return query.toString();
    }

    /**
     *
     * @param query
     * @param preparedStmtList
     */
    private void addClauseIfRequired(StringBuilder query, List<Object> preparedStmtList) {
        if (preparedStmtList.isEmpty()) {
            query.append(" WHERE ");
        } else {
            query.append(" AND ");
        }
    }

    /**
     *
     * @param ids
     * @return
     */
    private String createQuery(List<String> ids) {
        StringBuilder builder = new StringBuilder();
        int length = ids.size();
        for (int i = 0; i < length; i++) {
            builder.append(" ?");
            if (i != length - 1)
                builder.append(",");
        }
        return builder.toString();
    }

    /**
     *
     * @param preparedStmtList
     * @param ids
     */
    private void addToPreparedStatement(List<Object> preparedStmtList, List<String> ids) {
        ids.forEach(id -> {
            preparedStmtList.add(id);
        });
    }
}