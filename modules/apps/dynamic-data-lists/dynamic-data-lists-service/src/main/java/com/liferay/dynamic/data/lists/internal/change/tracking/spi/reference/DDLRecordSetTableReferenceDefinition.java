/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.lists.internal.change.tracking.spi.reference;

import com.liferay.change.tracking.spi.reference.TableReferenceDefinition;
import com.liferay.change.tracking.spi.reference.builder.ChildTableReferenceInfoBuilder;
import com.liferay.change.tracking.spi.reference.builder.ParentTableReferenceInfoBuilder;
import com.liferay.dynamic.data.lists.model.DDLRecordSet;
import com.liferay.dynamic.data.lists.model.DDLRecordSetTable;
import com.liferay.dynamic.data.lists.model.DDLRecordSetVersionTable;
import com.liferay.dynamic.data.lists.service.persistence.DDLRecordSetPersistence;
import com.liferay.dynamic.data.mapping.model.DDMStructureLinkTable;
import com.liferay.dynamic.data.mapping.model.DDMStructureTable;
import com.liferay.portal.kernel.model.WorkflowDefinitionLinkTable;
import com.liferay.portal.kernel.service.persistence.BasePersistence;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Preston Crary
 */
@Component(service = TableReferenceDefinition.class)
public class DDLRecordSetTableReferenceDefinition
	implements TableReferenceDefinition<DDLRecordSetTable> {

	@Override
	public void defineChildTableReferences(
		ChildTableReferenceInfoBuilder<DDLRecordSetTable>
			childTableReferenceInfoBuilder) {

		childTableReferenceInfoBuilder.singleColumnReference(
			DDLRecordSetTable.INSTANCE.recordSetId,
			DDLRecordSetVersionTable.INSTANCE.recordSetId
		).classNameReference(
			DDLRecordSetTable.INSTANCE.recordSetId,
			DDMStructureLinkTable.INSTANCE.classPK, DDLRecordSet.class
		).classNameReference(
			DDLRecordSetTable.INSTANCE.recordSetId,
			WorkflowDefinitionLinkTable.INSTANCE.classPK, DDLRecordSet.class
		).resourcePermissionReference(
			DDLRecordSetTable.INSTANCE.recordSetId, DDLRecordSet.class
		);
	}

	@Override
	public void defineParentTableReferences(
		ParentTableReferenceInfoBuilder<DDLRecordSetTable>
			parentTableReferenceInfoBuilder) {

		parentTableReferenceInfoBuilder.groupedModel(
			DDLRecordSetTable.INSTANCE
		).singleColumnReference(
			DDLRecordSetTable.INSTANCE.DDMStructureId,
			DDMStructureTable.INSTANCE.structureId
		);
	}

	@Override
	public BasePersistence<?> getBasePersistence() {
		return _ddlRecordSetPersistence;
	}

	@Override
	public DDLRecordSetTable getTable() {
		return DDLRecordSetTable.INSTANCE;
	}

	@Reference
	private DDLRecordSetPersistence _ddlRecordSetPersistence;

}