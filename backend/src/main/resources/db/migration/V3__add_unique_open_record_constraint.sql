CREATE UNIQUE INDEX uk_menstrual_records_one_open_per_user
    ON menstrual_records (user_id)
    WHERE end_date IS NULL;