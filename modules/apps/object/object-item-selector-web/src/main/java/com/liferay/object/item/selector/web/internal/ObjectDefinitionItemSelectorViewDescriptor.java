/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.item.selector.web.internal;

import com.liferay.item.selector.ItemSelectorReturnType;
import com.liferay.item.selector.ItemSelectorViewDescriptor;
import com.liferay.item.selector.TableItemView;
import com.liferay.object.constants.ObjectPortletKeys;
import com.liferay.object.item.selector.ObjectDefinitionItemSelectorCriterion;
import com.liferay.object.item.selector.ObjectDefinitionItemSelectorReturnType;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectDefinitionSettingTable;
import com.liferay.object.model.ObjectDefinitionTable;
import com.liferay.object.service.ObjectDefinitionLocalService;
import com.liferay.petra.sql.dsl.DSLQueryFactoryUtil;
import com.liferay.petra.sql.dsl.expression.Predicate;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.portlet.SearchOrderByUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.CollatorUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.portal.kernel.util.OrderByComparatorFactoryUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.kernel.workflow.WorkflowConstants;

import jakarta.portlet.PortletURL;
import jakarta.portlet.RenderRequest;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * @author Jonathan McCann
 */
public class ObjectDefinitionItemSelectorViewDescriptor
	implements ItemSelectorViewDescriptor<ObjectDefinition> {

	public ObjectDefinitionItemSelectorViewDescriptor(
		HttpServletRequest httpServletRequest,
		ObjectDefinitionItemSelectorCriterion
			objectDefinitionItemSelectorCriterion,
		ObjectDefinitionLocalService objectDefinitionLocalService,
		PortletURL portletURL, RenderRequest renderRequest) {

		_httpServletRequest = httpServletRequest;
		_objectDefinitionItemSelectorCriterion =
			objectDefinitionItemSelectorCriterion;
		_objectDefinitionLocalService = objectDefinitionLocalService;
		_portletURL = portletURL;
		_renderRequest = renderRequest;

		_themeDisplay = (ThemeDisplay)httpServletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);
	}

	@Override
	public String getDefaultDisplayStyle() {
		return "list";
	}

	@Override
	public String[] getDisplayViews() {
		return new String[0];
	}

	@Override
	public ItemDescriptor getItemDescriptor(ObjectDefinition objectDefinition) {
		return new ObjectDefinitionItemDescriptor(
			_httpServletRequest, objectDefinition);
	}

	@Override
	public ItemSelectorReturnType getItemSelectorReturnType() {
		return new ObjectDefinitionItemSelectorReturnType();
	}

	@Override
	public String[] getOrderByKeys() {
		return new String[] {"label", "modified-date"};
	}

	@Override
	public SearchContainer<ObjectDefinition> getSearchContainer()
		throws PortalException {

		if (_objectDefinitionSearchContainer != null) {
			return _objectDefinitionSearchContainer;
		}

		SearchContainer<ObjectDefinition> objectDefinitionSearchContainer =
			new SearchContainer<>(
				_renderRequest, _portletURL, null, "there-are-no-objects");

		objectDefinitionSearchContainer.setId("selectObjectDefinition");
		objectDefinitionSearchContainer.setOrderByCol(_getOrderByCol());
		objectDefinitionSearchContainer.setOrderByType(_getOrderByType());

		Predicate predicate = _getPredicate(
			_objectDefinitionItemSelectorCriterion.
				getObjectDefinitionSettingName());

		if (Objects.equals(_getOrderByCol(), "modified-date")) {
			OrderByComparator<ObjectDefinition> orderByComparator =
				OrderByComparatorFactoryUtil.create(
					"ObjectDefinition", "modifiedDate",
					Objects.equals(_getOrderByType(), "asc"));

			objectDefinitionSearchContainer.setResultsAndTotal(
				() -> _objectDefinitionLocalService.dslQuery(
					DSLQueryFactoryUtil.select(
						ObjectDefinitionTable.INSTANCE
					).from(
						ObjectDefinitionTable.INSTANCE
					).where(
						predicate
					).orderBy(
						ObjectDefinitionTable.INSTANCE, orderByComparator
					).limit(
						objectDefinitionSearchContainer.getStart(),
						objectDefinitionSearchContainer.getEnd()
					)),
				_objectDefinitionLocalService.dslQueryCount(
					DSLQueryFactoryUtil.count(
					).from(
						ObjectDefinitionTable.INSTANCE
					).where(
						predicate
					)));
		}
		else {
			objectDefinitionSearchContainer.setResultsAndTotal(
				_getObjectDefinitions(predicate));
		}

		_objectDefinitionSearchContainer = objectDefinitionSearchContainer;

		return _objectDefinitionSearchContainer;
	}

	@Override
	public TableItemView getTableItemView(ObjectDefinition objectDefinition) {
		return new ObjectDefinitionTableItemView(objectDefinition);
	}

	@Override
	public boolean isShowBreadcrumb() {
		return false;
	}

	@Override
	public boolean isShowSearch() {
		return false;
	}

	private List<ObjectDefinition> _getObjectDefinitions(Predicate predicate) {
		Comparator<ObjectDefinition> comparator = Comparator.comparing(
			objectDefinition -> objectDefinition.getLabel(
				_themeDisplay.getLocale()),
			CollatorUtil.getInstance(_themeDisplay.getLocale()));

		if (Objects.equals(_getOrderByType(), "desc")) {
			comparator = comparator.reversed();
		}

		List<ObjectDefinition> objectDefinitions =
			_objectDefinitionLocalService.dslQuery(
				DSLQueryFactoryUtil.select(
					ObjectDefinitionTable.INSTANCE
				).from(
					ObjectDefinitionTable.INSTANCE
				).where(
					predicate
				).orderBy(
					ObjectDefinitionTable.INSTANCE.objectDefinitionId.
						ascending()
				));

		return ListUtil.sort(objectDefinitions, comparator);
	}

	private String _getOrderByCol() {
		if (_orderByCol != null) {
			return _orderByCol;
		}

		_orderByCol = SearchOrderByUtil.getOrderByCol(
			_httpServletRequest, ObjectPortletKeys.OBJECT_DEFINITIONS,
			"object-definition-order-by-col", "label");

		return _orderByCol;
	}

	private String _getOrderByType() {
		if (_orderByType != null) {
			return _orderByType;
		}

		_orderByType = SearchOrderByUtil.getOrderByType(
			_httpServletRequest, ObjectPortletKeys.OBJECT_DEFINITIONS,
			"object-definition-order-by-type", "asc");

		return _orderByType;
	}

	private Predicate _getPredicate(String objectDefinitionSettingName) {
		Predicate predicate = ObjectDefinitionTable.INSTANCE.companyId.eq(
			_themeDisplay.getCompanyId()
		).and(
			ObjectDefinitionTable.INSTANCE.active.eq(true)
		).and(
			ObjectDefinitionTable.INSTANCE.status.eq(
				WorkflowConstants.STATUS_APPROVED)
		);

		if (Validator.isNull(objectDefinitionSettingName)) {
			return predicate.and(
				ObjectDefinitionTable.INSTANCE.system.eq(false));
		}

		return predicate.and(
			Predicate.withParentheses(
				Predicate.or(
					ObjectDefinitionTable.INSTANCE.objectDefinitionId.in(
						DSLQueryFactoryUtil.select(
							ObjectDefinitionSettingTable.INSTANCE.
								objectDefinitionId
						).from(
							ObjectDefinitionSettingTable.INSTANCE
						).where(
							ObjectDefinitionSettingTable.INSTANCE.companyId.eq(
								_themeDisplay.getCompanyId()
							).and(
								ObjectDefinitionSettingTable.INSTANCE.name.eq(
									objectDefinitionSettingName)
							).and(
								ObjectDefinitionSettingTable.INSTANCE.value.eq(
									StringPool.TRUE)
							)
						)),
					ObjectDefinitionTable.INSTANCE.system.eq(false))));
	}

	private final HttpServletRequest _httpServletRequest;
	private final ObjectDefinitionItemSelectorCriterion
		_objectDefinitionItemSelectorCriterion;
	private final ObjectDefinitionLocalService _objectDefinitionLocalService;
	private SearchContainer<ObjectDefinition> _objectDefinitionSearchContainer;
	private String _orderByCol;
	private String _orderByType;
	private final PortletURL _portletURL;
	private final RenderRequest _renderRequest;
	private final ThemeDisplay _themeDisplay;

}