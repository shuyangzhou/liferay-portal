/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.taglib.clay.sample.web.internal.display.context;

import com.liferay.frontend.taglib.clay.servlet.taglib.FileCard;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItemListBuilder;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.LabelItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.LabelItemListBuilder;
import com.liferay.portal.kernel.security.RandomUtil;

import java.util.List;

/**
 * @author Julien Castelain
 */
public class ClaySampleFileCard implements FileCard {

	@Override
	public List<DropdownItem> getActionDropdownItems() {
		if (_actionDropdownItems != null) {
			return _actionDropdownItems;
		}

		_actionDropdownItems = DropdownItemListBuilder.addGroup(
			dropdownGroupItem -> {
				dropdownGroupItem.setDropdownItems(
					DropdownItemListBuilder.add(
						dropdownItem -> {
							dropdownItem.setHref("#A");
							dropdownItem.setLabel("Option A");
						}
					).add(
						dropdownItem -> {
							dropdownItem.setHref("#B");
							dropdownItem.setLabel("Option B");
						}
					).add(
						dropdownItem -> dropdownItem.setType("divider")
					).build());

				dropdownGroupItem.setLabel("Group 1");
			}
		).addGroup(
			dropdownGroupItem -> {
				dropdownGroupItem.setDropdownItems(
					DropdownItemListBuilder.add(
						dropdownItem -> {
							dropdownItem.setHref("#C");
							dropdownItem.setLabel("Option A");
						}
					).add(
						dropdownItem -> {
							dropdownItem.setHref("#D");
							dropdownItem.setLabel("Option B");
						}
					).build());

				dropdownGroupItem.setLabel("Group 2");
			}
		).build();

		return _actionDropdownItems;
	}

	@Override
	public String getCssClass() {
		return "custom-file-card-css-class";
	}

	@Override
	public String getHref() {
		if (_href != null) {
			return _href;
		}

		return "#file-card-href";
	}

	@Override
	public String getIcon() {
		if (_icon != null) {
			return _icon;
		}

		return "document-default";
	}

	@Override
	public String getId() {
		_currentIdNumber = _currentIdNumber + 1;

		return "fileCardId" + _currentIdNumber;
	}

	@Override
	public String getInputName() {
		return "file-card-input-name";
	}

	@Override
	public String getInputValue() {
		return "file-card-input-value";
	}

	@Override
	public List<LabelItem> getLabels() {
		if (_labels != null) {
			return _labels;
		}

		return getLabels(1 + RandomUtil.nextInt(3));
	}

	public List<LabelItem> getLabels(int numItems) {
		return LabelItemListBuilder.add(
			labelItem -> {
				labelItem.setLabel("Recommended");
				labelItem.setStyle("success");
			}
		).add(
			() -> numItems > 1, labelItem -> labelItem.setLabel("Approved")
		).add(
			() -> numItems > 2,
			labelItem -> {
				labelItem.setLabel("Rejected");
				labelItem.setStyle("warning");
			}
		).build();
	}

	@Override
	public String getStickerLabel() {
		if (_stickerLabel != null) {
			return _stickerLabel;
		}

		return "DOC";
	}

	@Override
	public String getStickerShape() {
		return "";
	}

	@Override
	public String getStickerStyle() {
		if (_stickerStyle != null) {
			return _stickerStyle;
		}

		return "info";
	}

	@Override
	public String getSubtitle() {
		if (_subtitle != null) {
			return _subtitle;
		}

		return "File Action";
	}

	@Override
	public String getTitle() {
		if (_title != null) {
			return _title;
		}

		return "File Card";
	}

	@Override
	public boolean isDisabled() {
		return _disabled;
	}

	@Override
	public boolean isSelectable() {
		return _selectable;
	}

	@Override
	public boolean isSelected() {
		return _selected;
	}

	public void setDisabled(boolean disabled) {
		_disabled = disabled;
	}

	public void setHref(String href) {
		_href = href;
	}

	public void setIcon(String icon) {
		_icon = icon;
	}

	public void setLabels(int numItems) {
		_labels = getLabels(numItems);
	}

	public void setSelectable(boolean selectable) {
		_selectable = selectable;
	}

	public void setSelected(boolean selected) {
		_selected = selected;
	}

	public void setStickerLabel(String stickerLabel) {
		_stickerLabel = stickerLabel;
	}

	public void setStickerStyle(String stickerStyle) {
		_stickerStyle = stickerStyle;
	}

	public void setSubtitle(String subtitle) {
		_subtitle = subtitle;
	}

	public void setTitle(String title) {
		_title = title;
	}

	private List<DropdownItem> _actionDropdownItems;
	private int _currentIdNumber;
	private boolean _disabled;
	private String _href;
	private String _icon;
	private List<LabelItem> _labels;
	private boolean _selectable = true;
	private boolean _selected;
	private String _stickerLabel;
	private String _stickerStyle;
	private String _subtitle;
	private String _title;

}