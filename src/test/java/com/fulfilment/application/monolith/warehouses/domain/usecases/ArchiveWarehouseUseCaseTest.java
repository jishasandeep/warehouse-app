package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.exception.InvalidWarehouseException;
import com.fulfilment.application.monolith.warehouses.exception.WarehouseNotFoundException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

	@Test
	void archiveWarehouse_missingCode_throws() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		ArchiveWarehouseUseCase useCase = new ArchiveWarehouseUseCase(store);

		Warehouse warehouse = new Warehouse();

		assertThrows(InvalidWarehouseException.class, () -> useCase.archive(warehouse));
	}

	@Test
	void archiveWarehouse_notFound_throws() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		ArchiveWarehouseUseCase useCase = new ArchiveWarehouseUseCase(store);

		Warehouse warehouse = new Warehouse();
		warehouse.businessUnitCode = "MWH.404";

		assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(warehouse));
	}

	@Test
	void archiveWarehouse_success_setsArchivedAt() {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		Warehouse existing = new Warehouse();
		existing.businessUnitCode = "MWH.001";
		store.items.add(existing);

		ArchiveWarehouseUseCase useCase = new ArchiveWarehouseUseCase(store);

		Warehouse input = new Warehouse();
		input.businessUnitCode = "MWH.001";

		useCase.archive(input);

		assertNotNull(store.lastUpdated.archivedAt);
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
