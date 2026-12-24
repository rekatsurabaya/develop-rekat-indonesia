import React, { Component } from 'react';
import OptionItem from './OptionItem'
import OptionMarks from './OptionMarks'

class Options extends Component {
	state = {
		options: ["Option 1"],
		optionMarks: [],
		isOnly: true
	}

	componentWillReceiveProps = (nextProps) => {
		if (nextProps.value !== this.props.value && nextProps.optionWeightage !== this.props.optionWeightage) {
			let bIsOnly = false;
			if (!Array.isArray(nextProps.value)) {
				nextProps.value = ['Option 1'];
			}
			// if (!Array.isArray(nextProps.optionWeightage)) {
			// 	nextProps.optionWeightage = ['0'];
			// }
			if (nextProps.optionWeightage.length === 1) {
				bIsOnly = true;
			}
			this.setState({
				isOnly: bIsOnly,
				options: nextProps.value,
				optionMarks: nextProps.optionWeightage
			});
		}
	}

	componentDidMount = () => {

		let bIsOnly = false;
		if (!Array.isArray(this.props.value)) {
			this.props.value = ['Option 1'];
		}
		if (this.props.value.length === 1) {
			bIsOnly = true;
		}

		// if (!Array.isArray(this.props.optionWeightage)) {
		// 	this.props.optionWeightage = ['0'];
		// }
		if (this.props.optionWeightage && this.props.optionWeightage.length === 1) {
			bIsOnly = true;
		}

		this.setState({
			isOnly: bIsOnly,
			options: this.props.value,
			optionMarks: this.props.optionWeightage
		})
	}

	handleChange = (p_val, p_ind) => {
		this.setState(prevState => {
			let aTempArr = prevState.options;
			let aTempArrMarks = prevState.optionMarks;
			aTempArr[p_ind] = p_val;

			if (aTempArrMarks) {
				if (this.props.onChange) {
					this.props.onChange(aTempArr, aTempArrMarks, { name: this.props.name, lang: this.props.lang });
				}

				return {
					options: aTempArr,
					optionMarks: aTempArrMarks,
				}
			} else {
				if (this.props.onChange) {
					this.props.onChange(aTempArr, { name: this.props.name, lang: this.props.lang });
				}

				return {
					options: aTempArr
				}
			}

		});
	}

	handleMarksChange = (p_val, p_ind) => {
		this.setState(prevState => {
			let aTempArr = prevState.optionMarks;
			let aTempArrOptions = prevState.options;
			aTempArr[p_ind] = p_val;

			if (this.props.onChange) {
				this.props.onChange(aTempArr, aTempArrOptions, { name: this.props.name, lang: this.props.lang });
			}

			return {
				optionMarks: aTempArr,
				options: aTempArrOptions
			}
		});
	}

	handleAddEvent = (e) => {
		e.preventDefault();
		e.stopPropagation();
		this.setState(prevState => {
			let aTempArr = prevState.options,
				aTempMarksArr = prevState.optionMarks,
				nIndex = aTempArr.length + 1,
				sVal = "Option " + nIndex,
				sOptionMarksVal = "0";

			aTempArr.push(sVal);
			if (aTempMarksArr) {
				aTempMarksArr.push(sOptionMarksVal);

				if (this.props.onChange) {
					this.props.onChange(aTempArr, aTempMarksArr, { name: this.props.name, lang: this.props.lang });
				}

				return {
					options: aTempArr,
					optionMarks: aTempMarksArr,
					isOnly: aTempArr.length === 1
				}
			} else {
				if (this.props.onChange) {
					this.props.onChange(aTempArr, { name: this.props.name, lang: this.props.lang });
				}

				return {
					options: aTempArr,
					isOnly: aTempArr.length === 1
				}
			}
		})
	}

	handleDeleteOption = (p_ind) => {
		this.setState(prevState => {
			let aTempArr = prevState.options;
			let aTempMarksArr = prevState.optionMarks;
			aTempArr.splice(p_ind, 1);

			if (aTempMarksArr) {
				aTempMarksArr.splice(p_ind, 1);

				if (this.props.onChange) {
					this.props.onChange(aTempArr, aTempMarksArr, { name: this.props.name, lang: this.props.lang });
				}

				return {
					options: aTempArr,
					optionMarks: aTempMarksArr,
					isOnly: aTempArr.length === 1
				}
			} else {
				if (this.props.onChange) {
					this.props.onChange(aTempArr, { name: this.props.name, lang: this.props.lang });
				}

				return {
					options: aTempArr,
					isOnly: aTempArr.length === 1
				}
			}
		})
	}

	getOptionsDOM = () => {
		return this.state.options.map((val, ind) => {
			return (
				<>
					<OptionItem
						value={this.state.options[ind]}
						key={ind}
						index={ind}
						deleteOption={this.handleDeleteOption}
						changeHandler={this.handleChange}
						isOnly={this.state.isOnly && this.state.options.length === 1}
					/>
					{this.props.flag &&
						<OptionMarks
							value={this.state.optionMarks[ind]}
							key={`marks_${ind}`}
							index={ind}
							deleteOption={this.handleDeleteOption}
							changeHandler={this.handleMarksChange}
							isOnly={this.state.isOnly && this.state.optionMarks.length === 1}
						/>
					}
				</>
			)
		});
	}

	render() {
		return (
			<div>
				{this.getOptionsDOM()}
				<button className="btn btn-primary btn-sm" onClick={this.handleAddEvent}
					title="Add Nominals"
				>
					<i className="fa fa-plus"></i>
				</button>
			</div>
		);
	}
}

export default Options;