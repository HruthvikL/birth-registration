CREATE TABLE eg_bt_registration(
                                   id character varying(64),
                                   tenant_id character varying(64),
                                   application_number character varying(64),
                                   status character varying(64),
                                   baby_first_name character varying(64),
                                   baby_last_name character varying(64),
                                   father_uuid character varying(64),
                                   mother_uuid character varying(64),
                                   doctor_name character varying(64),
                                   hospital_name character varying(64),
                                   place_of_birth character varying(64),
                                   time_of_birth bigint,
                                   created_by character varying(64),
                                   last_modified_by character varying(64),
                                   created_time bigint,
                                   last_modified_time bigint,
                                   CONSTRAINT uk_eg_bt_registration UNIQUE (id)
);
CREATE TABLE eg_bt_address(
                              id character varying(64),
                              tenant_id character varying(64),
                              address character varying(256),
                              city character varying(64),
                              pin_code character varying(64),
                              registration_id character varying(64),
                              created_by character varying(64),
                              last_modified_by character varying(64),
                              created_time bigint,
                              last_modified_time bigint,
                              CONSTRAINT uk_eg_bt_address PRIMARY KEY (id),
                              CONSTRAINT fk_eg_bt_address FOREIGN KEY (registration_id) REFERENCES eg_bt_registration (id)
                                  ON UPDATE CASCADE
                                  ON DELETE CASCADE
);