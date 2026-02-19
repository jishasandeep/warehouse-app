package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.exception.InvalidWarehouseException;
import com.fulfilment.application.monolith.warehouses.exception.WarehouseNotFoundException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

	@Test
	void replaceWarehouse_notFound_throws() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store);

		Warehouse replacement = new Warehouse();
		replacement.businessUnitCode = "MWH.404";
		replacement.capacity = 10;
		replacement.stock = 0;

		assertThrows(WarehouseNotFoundException.class, () -> useCase.replace(replacement));
	}

	@Test
	void replaceWarehouse_capacityTooSmall_throws() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		Warehouse existing = new Warehouse();
		existing.businessUnitCode = "MWH.001";
		existing.stock = 10;
		store.items.add(existing);

		ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store);

		Warehouse replacement = new Warehouse();
		replacement.businessUnitCode = "MWH.001";
		replacement.capacity = 5;
		replacement.stock = 10;

		assertThrows(InvalidWarehouseException.class, () -> useCase.replace(replacement));
	}

	@Test
	void replaceWarehouse_stockMismatch_throws() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		Warehouse existing = new Warehouse();
		existing.businessUnitCode = "MWH.010";
		existing.stock = 10;
		store.items.add(existing);

		ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store);

		Warehouse replacement = new Warehouse();
		replacement.businessUnitCode = "MWH.010";
		replacement.capacity = 20;
		replacement.stock = 9;

		assertThrows(InvalidWarehouseException.class, () -> useCase.replace(replacement));
	}

	@Test
	void replaceWarehouse_archived_throws() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		Warehouse existing = new Warehouse();
		existing.businessUnitCode = "MWH.030";
		existing.stock = 10;
		existing.archivedAt = ZonedDateTime.now();
		store.items.add(existing);

		ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store);

		Warehouse replacement = new Warehouse();
		replacement.businessUnitCode = "MWH.030";
		replacement.capacity = 20;
		replacement.stock = 10;

		assertThrows(InvalidWarehouseException.class, () -> useCase.replace(replacement));
	}

	@Test
	void replaceWarehouse_success_updatesStore() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		Warehouse existing = new Warehouse();
		existing.businessUnitCode = "MWH.020";
		existing.stock = 10;
		store.items.add(existing);

		ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store);

		Warehouse replacement = new Warehouse();
		replacement.businessUnitCode = "MWH.020";
		replacement.capacity = 20;
		replacement.stock = 10;

		useCase.replace(replacement);

		assertEquals(replacement, store.lastUpdated);
	}

	private static class InMemoryWarehouseStore implements WarehouseStore {
		private final List<Warehouse> items = new ArrayList<>();
		private Warehouse lastUpdated;

		@Override
		public void create(Warehouse warehouse) {}

		@Override
		public void update(Warehouse warehouse) {
			lastUpdated = warehouse;
		}

		@Override
		public void remove(Warehouse warehouse) {}

		@Override
		public Warehouse findByBusinessUnitCode(String buCode) {
			return items.stream()
					.filter(item -> buCode.equals(item.businessUnitCode))
					.findFirst()
					.orElse(null);
		}

		@Override
		public List<Warehouse> findAllByLocation(String location) {
			return new ArrayList<>();
		}

		@Override
		public List<Warehouse> getAllWarehouses() {
			return new ArrayList<>();
		}
	}
}
