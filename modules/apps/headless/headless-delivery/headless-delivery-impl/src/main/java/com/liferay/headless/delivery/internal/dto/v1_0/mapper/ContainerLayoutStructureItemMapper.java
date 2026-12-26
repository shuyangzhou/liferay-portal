/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.delivery.internal.dto.v1_0.mapper;

import com.liferay.headless.delivery.dto.v1_0.FragmentInlineValue;
import com.liferay.headless.delivery.dto.v1_0.FragmentLink;
import com.liferay.headless.delivery.dto.v1_0.HtmlProperties;
import com.liferay.headless.delivery.dto.v1_0.Layout;
import com.liferay.headless.delivery.dto.v1_0.PageElement;
import com.liferay.headless.delivery.dto.v1_0.PageSectionDefinition;
import com.liferay.headless.delivery.internal.dto.v1_0.mapper.util.FragmentMappedValueUtil;
import com.liferay.headless.delivery.internal.dto.v1_0.mapper.util.LocalizedValueUtil;
import com.liferay.headless.delivery.internal.dto.v1_0.mapper.util.StyledLayoutStructureItemUtil;
import com.liferay.info.item.InfoItemServiceRegistry;
import com.liferay.layout.converter.AlignConverter;
import com.liferay.layout.converter.BorderRadiusConverter;
import com.liferay.layout.converter.ContentDisplayConverter;
import com.liferay.layout.converter.ContentVisibilityConverter;
import com.liferay.layout.converter.FlexWrapConverter;
import com.liferay.layout.converter.HtmlTagConverter;
import com.liferay.layout.converter.JustifyConverter;
import com.liferay.layout.converter.MarginConverter;
import com.liferay.layout.converter.PaddingConverter;
import com.liferay.layout.converter.ShadowConverter;
import com.liferay.layout.util.constants.StyledLayoutStructureConstants;
import com.liferay.layout.util.structure.ContainerStyledLayoutStructureItem;
import com.liferay.layout.util.structure.LayoutStructureItem;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.Objects;
import java.util.function.Function;

/**
 * @author Jürgen Kappler
 */
public class ContainerLayoutStructureItemMapper
	extends BaseStyledLayoutStructureItemMapper {

	public ContainerLayoutStructureItemMapper(
		InfoItemServiceRegistry infoItemServiceRegistry, Portal portal) {

		super(infoItemServiceRegistry, portal);
	}

	@Override
	public PageElement getPageElement(
		long groupId, LayoutStructureItem layoutStructureItem,
		boolean saveInlineContent, boolean saveMappingConfiguration) {

		ContainerStyledLayoutStructureItem containerStyledLayoutStructureItem =
			(ContainerStyledLayoutStructureItem)layoutStructureItem;

		return new PageElement() {
			{
				setDefinition(
					() -> new PageSectionDefinition() {
						{
							setContentVisibility(
								() -> {
									String contentVisibility =
										containerStyledLayoutStructureItem.
											getContentVisibility();

									if (Validator.isNull(contentVisibility)) {
										return null;
									}

									return ContentVisibilityConverter.
										convertToExternalValue(
											contentVisibility);
								});
							setCssClasses(
								() ->
									StyledLayoutStructureItemUtil.getCssClasses(
										containerStyledLayoutStructureItem));
							setCustomCSS(
								() ->
									StyledLayoutStructureItemUtil.getCustomCSS(
										containerStyledLayoutStructureItem));
							setCustomCSSViewports(
								() ->
									StyledLayoutStructureItemUtil.
										getCustomCSSViewports(
											containerStyledLayoutStructureItem));
							setFragmentLink(
								() -> _toFragmentLink(
									containerStyledLayoutStructureItem.
										getLinkJSONObject(),
									saveMappingConfiguration));
							setFragmentStyle(
								() -> {
									JSONObject itemConfigJSONObject =
										containerStyledLayoutStructureItem.
											getItemConfigJSONObject();

									return toFragmentStyle(
										itemConfigJSONObject.getJSONObject(
											"styles"),
										saveMappingConfiguration);
								});
							setFragmentViewports(
								() -> getFragmentViewPorts(
									containerStyledLayoutStructureItem.
										getItemConfigJSONObject()));
							setHtmlProperties(
								() -> _toHtmlProperties(
									containerStyledLayoutStructureItem));
							setIndexed(
								() ->
									containerStyledLayoutStructureItem.
										isIndexed());
							setLayout(
								() -> _toLayout(
									containerStyledLayoutStructureItem));
							setName(
								() ->
									containerStyledLayoutStructureItem.
										getName());
						}
					});
				setId(layoutStructureItem::getItemId);
				setType(() -> Type.SECTION);
			}
		};
	}

	private FragmentLink _toFragmentLink(
		JSONObject jsonObject, boolean saveMapping) {

		if (jsonObject == null) {
			return null;
		}

		boolean saveFragmentMappedValue =
			FragmentMappedValueUtil.isSaveFragmentMappedValue(
				jsonObject, saveMapping);

		if (jsonObject.isNull("href") && !saveFragmentMappedValue) {
			return null;
		}

		return new FragmentLink() {
			{
				setHref(
					() -> {
						if (saveFragmentMappedValue) {
							return toFragmentMappedValue(
								toDefaultMappingValue(jsonObject, null),
								jsonObject);
						}

						return new FragmentInlineValue() {
							{
								setValue_i18n(
									() -> LocalizedValueUtil.toLocalizedValues(
										jsonObject.getJSONObject("href")));
							}
						};
					});
				setTarget(
					() -> {
						String target = jsonObject.getString("target");

						if (Validator.isNull(target)) {
							return null;
						}

						if (StringUtil.equalsIgnoreCase(target, "_parent") ||
							StringUtil.equalsIgnoreCase(target, "_top")) {

							target = "_self";
						}

						return Target.create(
							StringUtil.upperCaseFirstLetter(
								target.substring(1)));
					});
			}
		};
	}

	private HtmlProperties _toHtmlProperties(
		ContainerStyledLayoutStructureItem containerStyledLayoutStructureItem) {

		String value = containerStyledLayoutStructureItem.getHtmlTag();

		if (Validator.isNull(value)) {
			return null;
		}

		return new HtmlProperties() {
			{
				setHtmlTag(
					() -> HtmlTag.create(
						HtmlTagConverter.convertToExternalValue(value)));
			}
		};
	}

	private Layout _toLayout(
		ContainerStyledLayoutStructureItem containerStyledLayoutStructureItem) {

		JSONObject itemConfigJSONObject =
			containerStyledLayoutStructureItem.getItemConfigJSONObject();

		JSONObject stylesJSONObject = itemConfigJSONObject.getJSONObject(
			"styles");

		return new Layout() {
			{
				setAlign(
					() -> {
						String align =
							containerStyledLayoutStructureItem.getAlign();

						if (Validator.isNull(align)) {
							return null;
						}

						return Align.create(
							AlignConverter.convertToExternalValue(align));
					});
				setBorderColor(
					() -> {
						Object borderColor = stylesJSONObject.get(
							"borderColor");

						if (Validator.isNull(borderColor)) {
							return null;
						}

						return GetterUtil.getString(borderColor);
					});
				setBorderRadius(
					() -> {
						Object borderRadius = stylesJSONObject.get(
							"borderRadius");

						if (Validator.isNull(borderRadius)) {
							return null;
						}

						return BorderRadius.create(
							BorderRadiusConverter.convertToExternalValue(
								GetterUtil.getString(borderRadius)));
					});
				setBorderWidth(
					() -> {
						Object borderWidth = stylesJSONObject.get(
							"borderWidth");

						if (Validator.isNull(borderWidth) ||
							(GetterUtil.getInteger(borderWidth) == 0)) {

							return null;
						}

						return GetterUtil.getInteger(borderWidth);
					});
				setContentDisplay(
					() -> {
						Object contentDisplay =
							containerStyledLayoutStructureItem.
								getContentDisplay();

						if (Validator.isNull(contentDisplay)) {
							return null;
						}

						return ContentDisplay.create(
							ContentDisplayConverter.convertToExternalValue(
								GetterUtil.getString(contentDisplay)));
					});
				setFlexWrap(
					() -> {
						String flexWrap =
							containerStyledLayoutStructureItem.getFlexWrap();

						if (Validator.isNull(flexWrap)) {
							return null;
						}

						return FlexWrap.create(
							FlexWrapConverter.convertToExternalValue(flexWrap));
					});
				setJustify(
					() -> {
						String justify =
							containerStyledLayoutStructureItem.getJustify();

						if (Validator.isNull(justify)) {
							return null;
						}

						return Justify.create(
							JustifyConverter.convertToExternalValue(justify));
					});
				setMarginBottom(
					() -> _toSpacing(
						MarginConverter::convertToExternalValue, "marginBottom",
						stylesJSONObject));
				setMarginLeft(
					() -> _toSpacing(
						MarginConverter::convertToExternalValue, "marginLeft",
						stylesJSONObject));
				setMarginRight(
					() -> _toSpacing(
						MarginConverter::convertToExternalValue, "marginRight",
						stylesJSONObject));
				setMarginTop(
					() -> _toSpacing(
						MarginConverter::convertToExternalValue, "marginTop",
						stylesJSONObject));
				setOpacity(
					() -> {
						Object opacity = stylesJSONObject.get("opacity");

						if (Validator.isNull(opacity) ||
							Objects.equals(opacity, "100")) {

							return null;
						}

						return GetterUtil.getInteger(opacity, 100);
					});
				setPaddingBottom(
					() -> _toSpacing(
						PaddingConverter::convertToExternalValue,
						"paddingBottom", stylesJSONObject));
				setPaddingLeft(
					() -> _toSpacing(
						PaddingConverter::convertToExternalValue, "paddingLeft",
						stylesJSONObject));
				setPaddingRight(
					() -> _toSpacing(
						PaddingConverter::convertToExternalValue,
						"paddingRight", stylesJSONObject));
				setPaddingTop(
					() -> _toSpacing(
						PaddingConverter::convertToExternalValue, "paddingTop",
						stylesJSONObject));
				setShadow(
					() -> {
						Object shadow = stylesJSONObject.get("shadow");

						if (Validator.isNull(shadow)) {
							return null;
						}

						return Shadow.create(
							ShadowConverter.convertToExternalValue(
								GetterUtil.getString(shadow)));
					});
				setWidthType(
					() -> {
						String widthType =
							containerStyledLayoutStructureItem.getWidthType();

						if (Validator.isNull(widthType) ||
							Objects.equals(
								widthType,
								StyledLayoutStructureConstants.WIDTH_TYPE)) {

							return null;
						}

						return WidthType.create(
							StringUtil.upperCaseFirstLetter(widthType));
					});
			}
		};
	}

	private Integer _toSpacing(
		Function<String, String> function, String propertyKey,
		JSONObject stylesJSONObject) {

		Object value = stylesJSONObject.get(propertyKey);

		if (Validator.isNull(value)) {
			return null;
		}

		String externalValue = function.apply(GetterUtil.getString(value));

		if (Validator.isNull(externalValue)) {
			return null;
		}

		return GetterUtil.getInteger(externalValue);
	}

}