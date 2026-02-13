package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.exception.InvalidWarehouseException;
import com.fulfilment.application.monolith.warehouses.exception.LocationNotFoundException;
import com.fulfilment.application.monolith.warehouses.exception.WarehouseConflictException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

	@Test
	void createWarehouse_success() throws Exception {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		CreateWarehouseUseCase useCase = new CreateWarehouseUseCase(store);
		setLocationResolver(useCase, id -> new Location(id, 2, 50));

		Warehouse warehouse = new Warehouse();
		warehouse.businessUnitCode = "MWH.999";
		warehouse.location = "ZWOLLE-002";
		warehouse.capacity = 20;
		warehouse.stock = 10;

		useCase.create(warehouse);

		assertEquals(1, store.items.size());
		assertNotNull(store.items.get(0).creationAt);
	}

	@Test
	void createWarehouse_duplicateBusinessUnit_throwsConflict() throws Exception {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		Warehouse existing = new Warehouse();
		existing.businessUnitCode = "MWH.001";
		store.items.add(existing);

		CreateWarehouseUseCase useCase = new CreateWarehouseUseCase(store);
		setLocationResolver(useCase, id -> new Location(id, 2, 50));

		Warehouse warehouse = new Warehouse();
		warehouse.businessUnitCode = "MWH.001";
		warehouse.location = "ZWOLLE-002";
		warehouse.capacity = 10;
		warehouse.stock = 5;

		assertThrows(WarehouseConflictException.class, () -> useCase.create(warehouse));
	}

	@Test
	void createWarehouse_invalidLocation_throwsLocationNotFound() throws Exception {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		CreateWarehouseUseCase useCase = new CreateWarehouseUseCase(store);
		setLocationResolver(useCase, id -> { throw new LocationNotFoundException(id); });

		Warehouse warehouse = new Warehouse();
		warehouse.businessUnitCode = "MWH.101";
		warehouse.location = "INVALID";
		warehouse.capacity = 10;
		warehouse.stock = 5;

		assertThrows(LocationNotFoundException.class, () -> useCase.create(warehouse));
	}

	@Test
	void createWarehouse_capacityExceedsLocation_throwsInvalid() throws Exception {
		InMemoryWarehouseStore store = new InMemoryWarehouseStore();
		CreateWarehouseUseCase useCase = new CreateWarehouseUseCase(store);
		setLocationResolver(useCase, id -> new Location(id, 2, 40));

		Warehouse warehouse = new Warehouse();
		warehouse.businessUnitCode = "MWH.202";
		warehouse.location = "ZWOLLE-001";
		warehouse.capacity = 50;
		warehouse.stock = 10;

		assertThrows(InvalidWarehouseException.class, () -> useCase.create(warehouse));
	}

	private void setLocationResolver(CreateWarehouseUseCase useCase, LocationResolver resolver)
			throws Exception {
		Field field = CreateWarehouseUseCase.class.getDeclaredField("locationResolver");
		field.setAccessible(true);
		field.set(useCase, resolver);
	}

	private static class InMemoryWarehouseStore implements WarehouseStore {
		private final List<Warehouse> items = new ArrayList<>();

		@Override
		public void create(Warehouse warehouse) {
			items.add(warehouse);
		}

		@Override
		public void update(Warehouse warehouse) {
			// no-op for these tests
		}

		@Override
		public void remove(Warehouse warehouse) {
			items.remove(warehouse);
		}

		@Override
		public Warehouse findByBusinessUnitCode(String buCode) {
			return items.stream()
					.filter(item -> buCode.equals(item.businessUnitCode))
					.findFirst()
					.orElse(null);
		}

		@Override
		public List<Warehouse> findAllByLocation(String location) {
			List<Warehouse> result = new ArrayList<>();
			for (Warehouse item : items) {
				if (location.equals(item.location)) {
					result.add(item);
				}
			}
			return result;
		}

		@Override
		public List<Warehouse> getAllWarehouses() {
			return new ArrayList<>(items);
		}
	}
}
