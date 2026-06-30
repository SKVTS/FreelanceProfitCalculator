package com.freelance.calculator.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import com.freelance.calculator.model.Calculation;
import java.util.List;

@Dao
public interface CalculationDao {

    @Insert
    void insert(Calculation calculation);

    @Query("SELECT * FROM calculations ORDER BY calculationDate DESC")
    List<Calculation> getAllCalculations();

    @Query("SELECT * FROM calculations WHERE id = :id")
    Calculation getCalculationById(int id);

    @Delete
    void delete(Calculation calculation);

    @Query("DELETE FROM calculations")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM calculations")
    int getCount();
}